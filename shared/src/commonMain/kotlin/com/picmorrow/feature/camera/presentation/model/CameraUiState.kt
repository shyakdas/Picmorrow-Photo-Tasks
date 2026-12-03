package com.picmorrow.feature.camera.presentation.model

import org.jetbrains.compose.resources.StringResource

data class CameraUiState(
    val contentUiState: CameraContentUiState = CameraContentUiState(),
    val captureStatusRes: StringResource? = null,
)
