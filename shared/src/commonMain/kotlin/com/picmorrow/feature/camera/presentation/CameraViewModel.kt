package com.picmorrow.feature.camera.presentation

import androidx.lifecycle.ViewModel
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.NoOpAnalyticsTracker
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.crash.NoOpCrashReporter
import com.picmorrow.feature.camera.presentation.model.CameraUiState
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.resources.Res
import com.picmorrow.resources.camera_photo_failed
import com.picmorrow.resources.camera_photo_saved
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CameraViewModel(
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
    private val crashReporter: CrashReporter = NoOpCrashReporter,
) : ViewModel() {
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
        analytics.logEvent(AnalyticsEvent.CameraFlashToggled(enabled = _uiState.value.contentUiState.flashEnabled))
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
        _uiState.value.contentUiState.selectedCategory?.let { selected ->
            analytics.logEvent(AnalyticsEvent.CameraCategorySelected(category = selected.name))
        }
    }

    fun onPhotoCaptured() {
        val category = _uiState.value.contentUiState.selectedCategory
        analytics.logEvent(AnalyticsEvent.PhotoCaptured(category = category?.name))
        _uiState.update { state ->
            state.copy(captureStatusRes = Res.string.camera_photo_saved)
        }
    }

    fun onPhotoCaptureFailed(error: Throwable) {
        analytics.logEvent(AnalyticsEvent.PhotoCaptureFailed)
        crashReporter.recordNonFatal(error)
        _uiState.update { state ->
            state.copy(captureStatusRes = Res.string.camera_photo_failed)
        }
    }
}
