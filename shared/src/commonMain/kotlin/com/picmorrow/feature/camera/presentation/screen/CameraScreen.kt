package com.picmorrow.feature.camera.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picmorrow.feature.camera.platform.rememberCameraCaptureController
import com.picmorrow.feature.camera.presentation.CameraViewModel
import com.picmorrow.feature.camera.presentation.components.CameraBackground
import com.picmorrow.feature.camera.presentation.components.CameraContent
import com.picmorrow.feature.camera.presentation.components.CameraTopBar
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CameraScreen(
    onCloseClick: () -> Unit,
    onPhotoCaptured: (photoPath: String, PhotoTaskCategory) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CameraViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val captureController = rememberCameraCaptureController()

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
    }
}
