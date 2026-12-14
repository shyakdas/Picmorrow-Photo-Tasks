package com.picmorrow.feature.taskdetails.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.NoOpAnalyticsTracker
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.crash.NoOpCrashReporter
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskDetailsRepository
import com.picmorrow.feature.review.domain.NoReviewMoments
import com.picmorrow.feature.review.domain.ReviewMoments
import com.picmorrow.feature.taskdetails.domain.GalleryAccessDeniedException
import com.picmorrow.feature.taskdetails.domain.TaskPhotoStorage
import com.picmorrow.feature.taskdetails.presentation.model.TaskDetailsUiState
import com.picmorrow.resources.Res
import com.picmorrow.resources.task_details_complete_failed
import com.picmorrow.resources.task_details_delete_failed
import com.picmorrow.resources.task_details_gallery_access_denied
import com.picmorrow.resources.task_details_save_to_gallery_failed
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@Suppress("LongParameterList") // Defaults keep the tests short; Koin passes every dependency.
class TaskDetailsViewModel(
    private val taskId: Long,
    private val repository: PhotoTaskDetailsRepository,
    private val photoStorage: TaskPhotoStorage,
    private val currentTimeMillis: () -> Long = ::nowMillis,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
    private val reviewMoments: ReviewMoments = NoReviewMoments,
    private val crashReporter: CrashReporter = NoOpCrashReporter,
) : ViewModel() {
    private val _uiState = MutableStateFlow<TaskDetailsUiState>(TaskDetailsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = repository.findById(taskId)
                ?.let(TaskDetailsUiState::Content)
                ?: TaskDetailsUiState.NotFound
        }
    }

    fun saveToGalleryAndComplete() = complete(saveToGallery = true)

    fun completeForReview() = complete(saveToGallery = false)

    /** Call after the task card was handed to the share sheet. */
    fun onCardShared() {
        val task = (_uiState.value as? TaskDetailsUiState.Content)?.task ?: return
        analytics.logEvent(AnalyticsEvent.TaskShared(category = task.category.name))
    }

    /** Call once the error message has been shown to the user. */
    fun clearError() {
        _uiState.update { state ->
            if (state is TaskDetailsUiState.Content) state.copy(errorMessageRes = null) else state
        }
    }

    @Suppress("TooGenericExceptionCaught")
    fun deletePhotoAndTask() {
        val content = _uiState.value as? TaskDetailsUiState.Content ?: return
        if (content.isCompleting) return

        _uiState.value = content.copy(isCompleting = true, errorMessageRes = null)
        viewModelScope.launch {
            try {
                repository.delete(taskId)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                logger.e(exception) { "Failed to delete task $taskId" }
                crashReporter.recordNonFatal(exception)
                analytics.logEvent(AnalyticsEvent.TaskDeleteFailed)
                _uiState.value = content.copy(errorMessageRes = Res.string.task_details_delete_failed)
                return@launch
            }
            try {
                photoStorage.deleteLocalPhoto(content.task.photoPath)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // The task is already removed; an orphaned private file must not restore it.
                logger.w(exception) { "Task $taskId deleted but its photo could not be removed" }
                crashReporter.recordNonFatal(exception)
            }
            analytics.logEvent(AnalyticsEvent.TaskDeleted)
            _uiState.value = TaskDetailsUiState.Deleted
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private fun complete(saveToGallery: Boolean) {
        val content = _uiState.value as? TaskDetailsUiState.Content ?: return
        if (content.task.completedAtMillis != null || content.isCompleting) return

        _uiState.value = content.copy(isCompleting = true, errorMessageRes = null)
        viewModelScope.launch {
            val completedAtMillis = currentTimeMillis()
            try {
                if (saveToGallery) photoStorage.saveToGallery(content.task.photoPath)
                repository.complete(taskId, completedAtMillis, saveToGallery)
                _uiState.value = content.copy(
                    task = content.task.copy(
                        completedAtMillis = completedAtMillis,
                        isSavedToGallery = saveToGallery,
                    ),
                )
                analytics.logEvent(AnalyticsEvent.TaskCompleted(AnalyticsEvent.Source.Details, saveToGallery))
                reviewMoments.onTaskCompleted()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: GalleryAccessDeniedException) {
                // A refused gallery permission is the user's choice, not a bug, so Crashlytics never hears of it.
                onCompleteFailed(content, exception, saveToGallery)
            } catch (exception: Exception) {
                crashReporter.recordNonFatal(exception)
                onCompleteFailed(content, exception, saveToGallery)
            }
        }
    }

    private fun onCompleteFailed(
        content: TaskDetailsUiState.Content,
        exception: Exception,
        saveToGallery: Boolean,
    ) {
        logger.e(exception) { "Failed to complete task $taskId (saveToGallery=$saveToGallery)" }
        val reason = completionFailureReason(exception, saveToGallery)
        analytics.logEvent(AnalyticsEvent.TaskCompleteFailed(reason = reason))
        _uiState.value = content.copy(errorMessageRes = completionErrorMessage(exception, saveToGallery))
    }

    private fun completionErrorMessage(
        exception: Exception,
        saveToGallery: Boolean,
    ): StringResource =
        when {
            exception is GalleryAccessDeniedException -> Res.string.task_details_gallery_access_denied
            saveToGallery -> Res.string.task_details_save_to_gallery_failed
            else -> Res.string.task_details_complete_failed
        }

    private fun completionFailureReason(exception: Exception, saveToGallery: Boolean): String =
        when {
            exception is GalleryAccessDeniedException -> "gallery_denied"
            saveToGallery -> "gallery_failed"
            else -> "failed"
        }

    private companion object {
        val logger = Logger.withTag("TaskDetailsViewModel")
    }
}

@OptIn(ExperimentalTime::class)
private fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()
