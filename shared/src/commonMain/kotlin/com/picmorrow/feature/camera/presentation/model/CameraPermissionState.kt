package com.picmorrow.feature.camera.presentation.model

/** [analyticsValue] is the status sent with the camera permission analytics event. */
enum class CameraPermissionState(val analyticsValue: String) {
    Granted("granted"),
    Requestable("requestable"),
    Rationale("denied"),
    PermanentlyDenied("permanently_denied"),
}

fun resolveCameraPermissionState(
    isGranted: Boolean,
    shouldShowRationale: Boolean,
    hasRequestedPermission: Boolean,
): CameraPermissionState = when {
    isGranted -> CameraPermissionState.Granted
    shouldShowRationale -> CameraPermissionState.Rationale
    hasRequestedPermission -> CameraPermissionState.PermanentlyDenied
    else -> CameraPermissionState.Requestable
}
