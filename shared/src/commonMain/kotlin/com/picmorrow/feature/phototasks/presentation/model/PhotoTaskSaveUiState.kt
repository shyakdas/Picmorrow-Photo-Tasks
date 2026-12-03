package com.picmorrow.feature.phototasks.presentation.model

import org.jetbrains.compose.resources.StringResource


data class PhotoTaskSaveUiState(
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessageRes: StringResource? = null,
)
