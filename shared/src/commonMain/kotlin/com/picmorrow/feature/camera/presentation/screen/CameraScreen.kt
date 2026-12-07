package com.picmorrow.feature.camera.presentation.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picmorrow.feature.camera.platform.rememberCameraCaptureController
import com.picmorrow.feature.camera.presentation.CameraViewModel
import com.picmorrow.feature.camera.presentation.components.CameraBackground
import com.picmorrow.feature.camera.presentation.components.CameraContent
import com.picmorrow.feature.camera.presentation.components.CameraTopBar
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.ui.motion.motionEnabled
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CameraScreen(
    onCloseClick: () -> Unit,
    onPhotoCaptured: (photoPath: String, PhotoTaskCategory?) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CameraViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val captureController = rememberCameraCaptureController()
    // A quick white flash over the preview at the moment of capture, like a real shutter.
    val shutterFlash = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val animateFlash = motionEnabled()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CameraBackground),
    ) {
        CameraTopBar(
            onCloseClick = onCloseClick,
            flashEnabled = uiState.contentUiState.flashEnabled,
            onFlashClick = viewModel::toggleFlash,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        CameraContent(
            captureController = captureController,
            uiState = uiState.contentUiState,
            onCategorySelected = viewModel::selectCategory,
            onCaptureClick = {
                if (animateFlash) {
                    scope.launch {
                        shutterFlash.snapTo(SHUTTER_FLASH_ALPHA)
                        shutterFlash.animateTo(0f, tween(SHUTTER_FLASH_MILLIS))
                    }
                }
                val capturedCategory = uiState.contentUiState.selectedCategory
                captureController.capturePhoto(
                    onSaved = { photoPath ->
                        viewModel.onPhotoCaptured()
                        onPhotoCaptured(photoPath, capturedCategory)
                    },
                    onError = viewModel::onPhotoCaptureFailed,
                )
            },
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = shutterFlash.value }
                .background(Color.White),
        )
    }
}

private const val SHUTTER_FLASH_ALPHA = 0.85f
private const val SHUTTER_FLASH_MILLIS = 280
