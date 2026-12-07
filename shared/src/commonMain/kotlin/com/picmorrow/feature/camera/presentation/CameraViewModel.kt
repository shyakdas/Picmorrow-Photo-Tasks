package com.picmorrow.feature.camera.presentation

import androidx.lifecycle.ViewModel
import com.picmorrow.feature.camera.presentation.model.CameraUiState
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.resources.Res
import com.picmorrow.resources.camera_photo_failed
import com.picmorrow.resources.camera_photo_saved
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CameraViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    fun toggleFlash() {
        _uiState.update { state ->
            state.copy(
                contentUiState = state.contentUiState.copy(
                    flashEnabled = !state.contentUiState.flashEnabled,
                ),
            )
        }
    }

    /** Picks [category], or clears the pick when it is already selected. */
    fun selectCategory(category: PhotoTaskCategory) {
        _uiState.update { state ->
            val current = state.contentUiState.selectedCategory
            state.copy(
                contentUiState = state.contentUiState.copy(
                    selectedCategory = category.takeUnless { it == current },
                ),
            )
        }
    }

    fun onPhotoCaptured() {
        _uiState.update { state ->
            state.copy(captureStatusRes = Res.string.camera_photo_saved)
        }
    }

    fun onPhotoCaptureFailed() {
        _uiState.update { state ->
            state.copy(captureStatusRes = Res.string.camera_photo_failed)
        }
    }
}
