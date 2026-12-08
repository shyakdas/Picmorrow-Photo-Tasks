package com.picmorrow.feature.phototasks.presentation.model

import com.picmorrow.feature.phototasks.domain.reading.PhotoDeadline
import com.picmorrow.feature.phototasks.domain.reading.PhotoReading
import com.picmorrow.feature.phototasks.domain.reading.TaskSuggestion

/** Progress of reading the text in a new task's photo on the device. */
sealed interface PhotoReadingUiState {
    data object Idle : PhotoReadingUiState

    data object Reading : PhotoReadingUiState

    /** [deadline] is a date or time the photo names as a limit, offered as a one-tap reminder. */
    data class Found(
        val reading: PhotoReading,
        val suggestion: TaskSuggestion?,
        val deadline: PhotoDeadline? = null,
    ) : PhotoReadingUiState

    data object NothingFound : PhotoReadingUiState
}
