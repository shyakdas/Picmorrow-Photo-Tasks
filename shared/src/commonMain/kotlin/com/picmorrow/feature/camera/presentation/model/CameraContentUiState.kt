package com.picmorrow.feature.camera.presentation.model

import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory

/**
 * @property selectedCategory the category the user picked before the shot, or null to let the photo's
 * text choose one on the New task screen.
 */
data class CameraContentUiState(
    val flashEnabled: Boolean = false,
    val selectedCategory: PhotoTaskCategory? = null,
)
