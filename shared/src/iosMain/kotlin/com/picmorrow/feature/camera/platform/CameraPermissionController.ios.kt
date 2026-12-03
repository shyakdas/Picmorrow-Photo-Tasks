package com.picmorrow.feature.camera.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.picmorrow.feature.camera.presentation.model.CameraPermissionState
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

private fun currentCameraPermissionState(): CameraPermissionState =
    when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
        AVAuthorizationStatusAuthorized -> CameraPermissionState.Granted
        AVAuthorizationStatusNotDetermined -> CameraPermissionState.Requestable
        // Denied or restricted: iOS never shows the prompt again, only Settings can change it.
        else -> CameraPermissionState.PermanentlyDenied
    }

@Composable
actual fun rememberCameraPermissionController(): CameraPermissionController {
    var permissionState by remember { mutableStateOf(currentCameraPermissionState()) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        permissionState = currentCameraPermissionState()
    }

    return remember {
        object : CameraPermissionController {
            override val state: CameraPermissionState
                get() = permissionState

            override fun request() {
                AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { _ ->
                    dispatch_async(dispatch_get_main_queue()) {
                        permissionState = currentCameraPermissionState()
                    }
                }
            }

            override fun openAppSettings() {
                val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
                UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
            }
        }
    }
}
