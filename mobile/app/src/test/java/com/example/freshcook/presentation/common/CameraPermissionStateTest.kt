package com.example.freshcook.presentation.common

import org.junit.Assert.assertEquals
import org.junit.Test

/** Regression tests for camera permission state. */
class CameraPermissionStateTest {
    /** Test case: first request uses system dialog. */
    @Test
    fun firstRequestUsesSystemDialog() {
        assertEquals(CameraPermissionAction.REQUEST, cameraPermissionAction(true, false, false, false))
    }

    /** Test case: denial with rationale allows explicit retry. */
    @Test
    fun denialWithRationaleAllowsExplicitRetry() {
        assertEquals(CameraPermissionAction.EXPLAIN_AND_REQUEST, cameraPermissionAction(true, false, true, true))
    }

    /** Test case: denial without rationale offers settings. */
    @Test
    fun denialWithoutRationaleOffersSettings() {
        assertEquals(CameraPermissionAction.OPEN_SETTINGS, cameraPermissionAction(true, false, false, true))
    }

    /** Test case: returning with permission opens camera. */
    @Test
    fun returningWithPermissionOpensCamera() {
        assertEquals(CameraPermissionAction.OPEN_CAMERA, cameraPermissionAction(true, true, false, true))
    }

    /** Test case: missing camera does not request permission. */
    @Test
    fun missingCameraDoesNotRequestPermission() {
        assertEquals(CameraPermissionAction.UNAVAILABLE, cameraPermissionAction(false, false, false, false))
        assertEquals(CameraPermissionAction.UNAVAILABLE, cameraPermissionAction(false, true, false, false))
    }
}
