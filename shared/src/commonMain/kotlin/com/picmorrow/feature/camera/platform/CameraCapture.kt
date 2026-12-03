package com.picmorrow.feature.camera.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

/** Takes photos for the live [CameraPreview] it is attached to. */
@Stable
interface CameraCaptureController {
    /** Saves a JPEG in the app's private photos folder and reports its absolute path. */
    fun capturePhoto(
        onSaved: (photoPath: String) -> Unit,
        onError: () -> Unit,
    )
}

@Composable
expect fun rememberCameraCaptureController(): CameraCaptureController

/** Live back-camera preview. [flashEnabled] turns the torch/flash on where the device has one. */
@Composable
expect fun CameraPreview(
    captureController: CameraCaptureController,
    flashEnabled: Boolean,
    modifier: Modifier = Modifier,
)
