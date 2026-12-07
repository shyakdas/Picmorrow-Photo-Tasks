package com.picmorrow.feature.camera.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.picmorrow.feature.camera.platform.rememberCameraPermissionController
import com.picmorrow.feature.camera.presentation.model.CameraPermissionState
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory

@Composable
fun CameraRoute(
    onCloseClick: () -> Unit,
    onPhotoCaptured: (photoPath: String, PhotoTaskCategory?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val permission = rememberCameraPermissionController()

    LaunchedEffect(Unit) {
        if (permission.state == CameraPermissionState.Requestable) {
            permission.request()
        }
    }

    if (permission.state == CameraPermissionState.Granted) {
        CameraScreen(
            onCloseClick = onCloseClick,
            onPhotoCaptured = onPhotoCaptured,
            modifier = modifier,
        )
    } else {
        CameraPermissionScreen(
            onCloseClick = onCloseClick,
            showRationale = permission.state == CameraPermissionState.Rationale,
            isPermanentlyDenied = permission.state == CameraPermissionState.PermanentlyDenied,
            onActionClick = {
                if (permission.state == CameraPermissionState.PermanentlyDenied) {
                    permission.openAppSettings()
                } else {
                    permission.request()
                }
            },
            modifier = modifier,
        )
    }
}
