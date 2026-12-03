package com.picmorrow.feature.camera.platform

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

// The AVFoundation camera arrives with the iOS app; until then capture reports an error and the
// preview is a plain black surface so the shared screens compile and render on iOS.
private object PendingIosCameraCaptureController : CameraCaptureController {
    override fun capturePhoto(
        onSaved: (photoPath: String) -> Unit,
        onError: () -> Unit,
    ) = onError()
}

@Composable
actual fun rememberCameraCaptureController(): CameraCaptureController = remember { PendingIosCameraCaptureController }

@Composable
actual fun CameraPreview(
    captureController: CameraCaptureController,
    flashEnabled: Boolean,
    modifier: Modifier,
) {
    Box(modifier = modifier.background(Color.Black))
}
