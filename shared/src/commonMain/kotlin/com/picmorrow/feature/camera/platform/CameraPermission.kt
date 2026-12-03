package com.picmorrow.feature.camera.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.picmorrow.feature.camera.presentation.model.CameraPermissionState

@Stable
interface CameraPermissionController {
    /** Current state; reading it from composition recomposes when it changes. */
    val state: CameraPermissionState

    /** Shows the system permission prompt. */
    fun request()

    /** Opens the app's page in system settings (used after a permanent denial). */
    fun openAppSettings()
}

@Composable
expect fun rememberCameraPermissionController(): CameraPermissionController
