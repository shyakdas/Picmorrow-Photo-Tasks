package com.picmorrow.feature.phototasks.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.picmorrow.feature.phototasks.domain.model.PhotoTaskDraft
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.feature.phototasks.domain.reading.FindDeadlineUseCase
import com.picmorrow.feature.phototasks.domain.reading.PhotoTextReader
import com.picmorrow.feature.phototasks.domain.reading.SuggestTaskUseCase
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

class NewPhotoTaskViewModel(
    private val savePhotoTask: SavePhotoTaskUseCase,
    private val taskPhotoStorage: TaskPhotoStorage,
    private val photoTextReader: PhotoTextReader = PhotoTextReader { null },
    private val suggestTask: SuggestTaskUseCase = SuggestTaskUseCase(),
    private val findDeadline: FindDeadlineUseCase = FindDeadlineUseCase(),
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
     * from it, along with any deadline it names (an expiry, a "collect by" date). [chosenCategory] is
     * the category picked before the shot, or null to let the text decide.
     * A different photo (a retake landing on the same screen) cancels the old read and starts again.
     */
    @OptIn(ExperimentalTime::class)
    @Suppress("TooGenericExceptionCaught")
    fun readPhoto(photoPath: String, chosenCategory: TaskCategory?) {
        if (photoPath == readPhotoPath) return
        readPhotoPath = photoPath
        readJob?.cancel()

        _readingState.value = PhotoReadingUiState.Reading
        readJob = viewModelScope.launch {
            _readingState.value = try {
                val reading = photoTextReader.read(photoPath)
                if (reading == null || reading.lines.isEmpty()) {
                    PhotoReadingUiState.NothingFound
                } else {
                    PhotoReadingUiState.Found(
                        reading = reading,
                        suggestion = suggestTask(reading, chosenCategory),
                        deadline = findDeadline(reading, Clock.System.now(), TimeZone.currentSystemDefault()),
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Logger.withTag(TAG).w(exception) { "Could not read the photo's text" }
                PhotoReadingUiState.NothingFound
            }
        }
    }

    @Suppress("TooGenericExceptionCaught")
    fun save(draft: PhotoTaskDraft) {
        if (_uiState.value.isSaving || _uiState.value.isSaved || isDiscarding) return

        if (draft.title.isBlank()) {
            _uiState.update { it.copy(errorMessageRes = Res.string.new_photo_task_title_required) }
            return
        }

        _uiState.update { it.copy(isSaving = true, errorMessageRes = null) }
        viewModelScope.launch {
            try {
                savePhotoTask(draft)
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Logger.withTag(TAG).e(exception) { "Failed to save photo task" }
                _uiState.update { it.copy(isSaving = false, errorMessageRes = Res.string.new_photo_task_save_failed) }
            }
        }
    }

    @Suppress("TooGenericExceptionCaught")
    fun discardCapture(photoPath: String, exitAction: NewPhotoTaskExitAction) {
        if (_uiState.value.isSaving || _uiState.value.isSaved || isDiscarding) return

        isDiscarding = true
        viewModelScope.launch {
            try {
                taskPhotoStorage.deleteLocalPhoto(photoPath)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Logger.withTag(TAG).e(exception) { "Failed to delete abandoned capture" }
            }
            _exitActions.send(exitAction)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessageRes = null) }
    }

    private companion object {
        const val TAG = "NewPhotoTaskViewModel"
    }
}

enum class NewPhotoTaskExitAction {
    Cancel,
    Retake,
}
