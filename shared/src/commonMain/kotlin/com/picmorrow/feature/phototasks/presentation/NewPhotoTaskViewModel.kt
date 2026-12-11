package com.picmorrow.feature.phototasks.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.NoOpAnalyticsTracker
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.crash.NoOpCrashReporter
import com.picmorrow.core.performance.NoOpPerformanceMonitor
import com.picmorrow.core.performance.PerformanceMonitor
import com.picmorrow.core.performance.TraceMetric
import com.picmorrow.core.performance.TraceName
import com.picmorrow.core.performance.measure
import com.picmorrow.feature.phototasks.domain.model.PhotoTaskDraft
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.feature.phototasks.domain.reading.FindDeadlineUseCase
import com.picmorrow.feature.phototasks.domain.reading.PhotoLabeler
import com.picmorrow.feature.phototasks.domain.reading.PhotoReading
import com.picmorrow.feature.phototasks.domain.reading.PhotoTextReader
import com.picmorrow.feature.phototasks.domain.reading.SuggestTaskFromLabelsUseCase
import com.picmorrow.feature.phototasks.domain.reading.SuggestTaskUseCase
import com.picmorrow.feature.phototasks.domain.reading.SuggestionSource
import com.picmorrow.feature.phototasks.domain.reading.TaskSuggestion
import com.picmorrow.feature.phototasks.domain.usecase.SavePhotoTaskUseCase
import com.picmorrow.feature.phototasks.presentation.model.PhotoReadingUiState
import com.picmorrow.feature.phototasks.presentation.model.PhotoTaskSaveUiState
import com.picmorrow.feature.taskdetails.domain.TaskPhotoStorage
import com.picmorrow.resources.Res
import com.picmorrow.resources.new_photo_task_save_failed
import com.picmorrow.resources.new_photo_task_title_required
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@Suppress("LongParameterList") // Everything past the photo storage has a default for tests.
class NewPhotoTaskViewModel(
    private val savePhotoTask: SavePhotoTaskUseCase,
    private val taskPhotoStorage: TaskPhotoStorage,
    private val photoTextReader: PhotoTextReader = PhotoTextReader { null },
    private val suggestTask: SuggestTaskUseCase = SuggestTaskUseCase(),
    private val findDeadline: FindDeadlineUseCase = FindDeadlineUseCase(),
    private val crashReporter: CrashReporter = NoOpCrashReporter,
    private val performance: PerformanceMonitor = NoOpPerformanceMonitor,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
    private val photoLabeler: PhotoLabeler = PhotoLabeler { null },
    private val suggestFromLabels: SuggestTaskFromLabelsUseCase = SuggestTaskFromLabelsUseCase(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(PhotoTaskSaveUiState())
    val uiState = _uiState.asStateFlow()

    private val _readingState = MutableStateFlow<PhotoReadingUiState>(PhotoReadingUiState.Idle)
    val readingState = _readingState.asStateFlow()

    private val _exitActions = Channel<NewPhotoTaskExitAction>(Channel.BUFFERED)
    val exitActions = _exitActions.receiveAsFlow()

    private var isDiscarding = false
    private var readPhotoPath: String? = null
    private var readJob: Job? = null

    /**
     * Reads the photo's text on the device once per photo, and suggests a title, notes and category
     * from it, along with any deadline it names (an expiry, a "collect by" date). When the text gives
     * no suggestion (a dripping tap, a plant, a jacket), what the photo shows suggests the title instead.
     * [chosenCategory] is the category picked before the shot, or null to let the photo decide.
     * A different photo (a retake landing on the same screen) cancels the old read and starts again.
     */
    fun readPhoto(photoPath: String, chosenCategory: TaskCategory?) {
        if (photoPath == readPhotoPath) return
        readPhotoPath = photoPath
        readJob?.cancel()

        _readingState.value = PhotoReadingUiState.Reading
        readJob = viewModelScope.launch {
            val textRead = readText(photoPath)
            val state = readingStateFor(textRead.reading, photoPath, chosenCategory)
            _readingState.value = state
            analytics.logEvent(readingEvent(state, textRead.failed))
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private suspend fun readText(photoPath: String): TextRead = try {
        val reading = performance.createTrace(TraceName.PhotoTextRead).measure { trace ->
            photoTextReader.read(photoPath).also { result ->
                trace.putMetric(TraceMetric.TextLines, result?.lines?.size?.toLong() ?: 0L)
            }
        }
        TextRead(reading, failed = false)
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Logger.withTag(TAG).w(exception) { "Could not read the photo's text" }
        crashReporter.recordNonFatal(exception)
        TextRead(reading = null, failed = true)
    }

    @OptIn(ExperimentalTime::class)
    private suspend fun readingStateFor(
        reading: PhotoReading?,
        photoPath: String,
        chosenCategory: TaskCategory?,
    ): PhotoReadingUiState {
        val textReading = reading?.takeIf { it.lines.isNotEmpty() }
        val textSuggestion = textReading?.let { suggestTask(it, chosenCategory) }
        val photoSuggestion = if (textSuggestion == null) suggestFromPhotoContent(photoPath, chosenCategory) else null
        return when {
            textReading != null -> PhotoReadingUiState.Found(
                reading = textReading,
                suggestion = textSuggestion ?: photoSuggestion,
                deadline = findDeadline(textReading, Clock.System.now(), TimeZone.currentSystemDefault()),
            )
            photoSuggestion != null -> PhotoReadingUiState.Found(
                reading = reading ?: PhotoReading(imageAspectRatio = 1f, lines = emptyList()),
                suggestion = photoSuggestion,
            )
            else -> PhotoReadingUiState.NothingFound
        }
    }

    /** Labels what the photo shows; a labeling failure only means there is no suggestion from it. */
    @Suppress("TooGenericExceptionCaught")
    private suspend fun suggestFromPhotoContent(photoPath: String, chosenCategory: TaskCategory?): TaskSuggestion? =
        try {
            photoLabeler.label(photoPath)?.let { labels -> suggestFromLabels(labels, chosenCategory) }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Logger.withTag(TAG).w(exception) { "Could not label the photo" }
            crashReporter.recordNonFatal(exception)
            null
        }

    private fun readingEvent(state: PhotoReadingUiState, failed: Boolean): AnalyticsEvent {
        val found = state as? PhotoReadingUiState.Found
        val lines = found?.reading?.lines?.size ?: 0
        val result = when {
            lines > 0 -> ReadFound
            failed -> ReadError
            else -> ReadNothing
        }
        return AnalyticsEvent.PhotoTextRead(
            result = result,
            lines = lines,
            suggestedCategory = found?.suggestion?.category?.name,
            deadlineFound = found?.deadline != null,
            suggestionSource = when (found?.suggestion?.source) {
                SuggestionSource.Text -> AnalyticsEvent.SuggestionSource.Text
                SuggestionSource.PhotoContent -> AnalyticsEvent.SuggestionSource.Image
                null -> AnalyticsEvent.SuggestionSource.None
            },
        )
    }

    @Suppress("TooGenericExceptionCaught")
    fun save(draft: PhotoTaskDraft) {
        if (_uiState.value.isSaving || _uiState.value.isSaved || isDiscarding) return

        if (draft.title.isBlank()) {
            _uiState.update { it.copy(errorMessageRes = Res.string.new_photo_task_title_required) }
            analytics.logEvent(AnalyticsEvent.TaskTitleMissing)
            return
        }

        _uiState.update { it.copy(isSaving = true, errorMessageRes = null) }
        viewModelScope.launch {
            try {
                savePhotoTask(draft)
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
                analytics.logEvent(taskCreatedEvent(draft))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Logger.withTag(TAG).e(exception) { "Failed to save photo task" }
                crashReporter.recordNonFatal(exception)
                analytics.logEvent(AnalyticsEvent.TaskSaveFailed)
                _uiState.update { it.copy(isSaving = false, errorMessageRes = Res.string.new_photo_task_save_failed) }
            }
        }
    }

    @Suppress("TooGenericExceptionCaught")
    fun discardCapture(photoPath: String, exitAction: NewPhotoTaskExitAction) {
        if (_uiState.value.isSaving || _uiState.value.isSaved || isDiscarding) return

        isDiscarding = true
        analytics.logEvent(AnalyticsEvent.TaskDiscarded(action = exitAction.name.lowercase()))
        viewModelScope.launch {
            try {
                taskPhotoStorage.deleteLocalPhoto(photoPath)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Logger.withTag(TAG).e(exception) { "Failed to delete abandoned capture" }
                crashReporter.recordNonFatal(exception)
            }
            _exitActions.send(exitAction)
        }
    }

    private fun taskCreatedEvent(draft: PhotoTaskDraft): AnalyticsEvent {
        val found = _readingState.value as? PhotoReadingUiState.Found
        val suggestion = found?.suggestion
        return AnalyticsEvent.TaskCreated(
            category = draft.category.name,
            aiSuggested = suggestion != null,
            aiTitleKept = suggestion != null && draft.title.trim() == suggestion.title.trim(),
            hasReminder = draft.reminderAtMillis != null,
            hasNotes = draft.notes.isNotBlank(),
            deadlineSuggested = found?.deadline != null,
        )
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessageRes = null) }
    }

    private companion object {
        const val TAG = "NewPhotoTaskViewModel"
        const val ReadFound = "found"
        const val ReadNothing = "nothing"
        const val ReadError = "error"
    }
}

/** The text read from a photo, or null with [failed] true when the reader threw. */
private data class TextRead(
    val reading: PhotoReading?,
    val failed: Boolean,
)

enum class NewPhotoTaskExitAction {
    Cancel,
    Retake,
}
