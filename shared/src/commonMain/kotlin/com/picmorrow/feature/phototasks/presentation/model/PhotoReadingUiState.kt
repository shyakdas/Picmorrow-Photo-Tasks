package com.picmorrow.feature.phototasks.presentation.model

import com.picmorrow.feature.phototasks.domain.reading.PhotoReading
import com.picmorrow.feature.phototasks.domain.reading.TaskSuggestion

/** Progress of reading the text in a new task's photo on the device. */
sealed interface PhotoReadingUiState {
    data object Idle : PhotoReadingUiState

    data object Reading : PhotoReadingUiState

    data class Found(
        val reading: PhotoReading,
        val suggestion: TaskSuggestion?,
    ) : PhotoReadingUiState

    data object NothingFound : PhotoReadingUiState
}
