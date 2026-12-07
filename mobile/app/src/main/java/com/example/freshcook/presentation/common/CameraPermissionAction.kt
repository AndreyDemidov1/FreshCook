package com.example.freshcook.presentation.common

internal enum class CameraPermissionAction {
    OPEN_CAMERA,
    REQUEST,
    EXPLAIN_AND_REQUEST,
    OPEN_SETTINGS,
    UNAVAILABLE,
}

/** A denied request without a rationale may mean the system will no longer show its dialog. */
internal fun cameraPermissionAction(
    available: Boolean,
    granted: Boolean,
    showRationale: Boolean,
    denied: Boolean,
): CameraPermissionAction =
    when {
        !available -> CameraPermissionAction.UNAVAILABLE
        granted -> CameraPermissionAction.OPEN_CAMERA
        showRationale -> CameraPermissionAction.EXPLAIN_AND_REQUEST
        denied -> CameraPermissionAction.OPEN_SETTINGS
        else -> CameraPermissionAction.REQUEST
    }
