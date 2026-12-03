package com.picmorrow.feature.camera.platform

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.picmorrow.core.common.hasCameraPermission
import com.picmorrow.feature.camera.data.CameraPermissionRequestTracker
import com.picmorrow.feature.camera.presentation.model.CameraPermissionState
import com.picmorrow.feature.camera.presentation.model.resolveCameraPermissionState
import org.koin.compose.koinInject

@Composable
actual fun rememberCameraPermissionController(): CameraPermissionController {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val tracker: CameraPermissionRequestTracker = koinInject()

    fun currentPermissionState(): CameraPermissionState =
        resolveCameraPermissionState(
            isGranted = context.hasCameraPermission(),
            shouldShowRationale = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA)
            } == true,
            hasRequestedPermission = tracker.hasRequestedPermission(),
        )

    var permissionState by rememberSaveable { mutableStateOf(currentPermissionState()) }
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            permissionState = if (isGranted) {
                CameraPermissionState.Granted
            } else {
                tracker.markPermissionRequested()
                currentPermissionState()
            }
        }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        permissionState = currentPermissionState()
    }

    return remember(launcher) {
        object : CameraPermissionController {
            override val state: CameraPermissionState
                get() = permissionState

            override fun request() {
                launcher.launch(Manifest.permission.CAMERA)
            }

            override fun openAppSettings() {
                context.openAppSettings()
            }
        }
    }
}

private fun Context.openAppSettings() {
    startActivity(
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null),
        ),
    )
}
