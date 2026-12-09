package com.picmorrow.feature.camera.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.feature.camera.platform.rememberCameraPermissionController
import com.picmorrow.feature.camera.presentation.model.CameraPermissionState
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import org.koin.compose.koinInject

@Composable
fun CameraRoute(
    onCloseClick: () -> Unit,
    onPhotoCaptured: (photoPath: String, PhotoTaskCategory?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val permission = rememberCameraPermissionController()
    val analytics = koinInject<AnalyticsTracker>()
    var lastPermissionState by remember { mutableStateOf<CameraPermissionState?>(null) }

    // Logs the answer to a permission prompt: any change after the state first seen on this screen.
    LaunchedEffect(permission.state) {
        val previous = lastPermissionState
        if (previous != null && previous != permission.state) {
            analytics.logEvent(AnalyticsEvent.CameraPermissionResult(permission.state.analyticsValue))
        }
        lastPermissionState = permission.state
    }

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
                    analytics.logEvent(AnalyticsEvent.CameraPermissionSettingsOpened)
                    permission.openAppSettings()
                } else {
                    permission.request()
                }
            },
            modifier = modifier,
        )
    }
}
