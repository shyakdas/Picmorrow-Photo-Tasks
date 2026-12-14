package com.picmorrow.feature.camera.presentation

import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.RecordingAnalyticsTracker
import com.picmorrow.core.crash.RecordingCrashReporter
import com.picmorrow.feature.camera.platform.PhotoCaptureException
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.resources.Res
import com.picmorrow.resources.camera_photo_failed
import com.picmorrow.resources.camera_photo_saved
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CameraViewModelTest {
    private val viewModel = CameraViewModel()

    @Test
    fun logsFlashCategoryAndCaptureEvents() {
        val analytics = RecordingAnalyticsTracker()
        val viewModel = CameraViewModel(analytics)

        viewModel.toggleFlash()
        viewModel.selectCategory(PhotoTaskCategory.Buy)
        viewModel.onPhotoCaptured()
        viewModel.selectCategory(PhotoTaskCategory.Buy)
        viewModel.onPhotoCaptureFailed(PhotoCaptureException("test"))

        assertEquals(
            listOf<AnalyticsEvent>(
                AnalyticsEvent.CameraFlashToggled(enabled = true),
                AnalyticsEvent.CameraCategorySelected(category = "Buy"),
                AnalyticsEvent.PhotoCaptured(category = "Buy"),
                AnalyticsEvent.PhotoCaptureFailed,
            ),
            analytics.events,
        )
    }

    @Test
    fun uiState_defaultsToNoCategoryAndFlashOff() {
        val uiState = viewModel.uiState.value

        assertFalse(uiState.contentUiState.flashEnabled)
        assertNull(uiState.contentUiState.selectedCategory)
        assertEquals(null, uiState.captureStatusRes)
    }

    @Test
    fun toggleFlash_togglesFlashState() {
        viewModel.toggleFlash()

        assertTrue(viewModel.uiState.value.contentUiState.flashEnabled)

        viewModel.toggleFlash()

        assertFalse(viewModel.uiState.value.contentUiState.flashEnabled)
    }

    @Test
    fun selectCategory_updatesSelectedCategory() {
        viewModel.selectCategory(PhotoTaskCategory.Remember)

        assertEquals(PhotoTaskCategory.Remember, viewModel.uiState.value.contentUiState.selectedCategory)
    }

    @Test
    fun selectCategory_again_clearsTheCategory() {
        viewModel.selectCategory(PhotoTaskCategory.Buy)
        viewModel.selectCategory(PhotoTaskCategory.Buy)

        assertNull(viewModel.uiState.value.contentUiState.selectedCategory)
    }

    @Test
    fun captureFailure_isReportedToCrashlyticsAsNonFatal() {
        val crashReporter = RecordingCrashReporter()
        val error = PhotoCaptureException("camera closed")

        CameraViewModel(crashReporter = crashReporter).onPhotoCaptureFailed(error)

        assertEquals(listOf<Throwable>(error), crashReporter.nonFatals)
    }

    @Test
    fun captureCallbacks_updateCaptureStatus() {
        viewModel.onPhotoCaptured()

        assertEquals(Res.string.camera_photo_saved, viewModel.uiState.value.captureStatusRes)

        viewModel.onPhotoCaptureFailed(PhotoCaptureException("test"))

        assertEquals(Res.string.camera_photo_failed, viewModel.uiState.value.captureStatusRes)
    }
}
