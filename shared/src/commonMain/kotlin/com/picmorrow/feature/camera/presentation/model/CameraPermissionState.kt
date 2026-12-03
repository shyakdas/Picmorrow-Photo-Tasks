package com.picmorrow.feature.camera.presentation.model

enum class CameraPermissionState {
    Granted,
    Requestable,
    Rationale,
    PermanentlyDenied,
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
