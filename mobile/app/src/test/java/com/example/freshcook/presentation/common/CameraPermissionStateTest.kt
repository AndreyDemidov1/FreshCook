package com.example.freshcook.presentation.common

import org.junit.Assert.assertEquals
import org.junit.Test

class CameraPermissionStateTest {
    @Test
    fun firstRequestUsesSystemDialog() {
        assertEquals(CameraPermissionAction.REQUEST, cameraPermissionAction(true, false, false, false))
    }

    @Test
    fun denialWithRationaleAllowsExplicitRetry() {
        assertEquals(CameraPermissionAction.EXPLAIN_AND_REQUEST, cameraPermissionAction(true, false, true, true))
    }

    @Test
    fun denialWithoutRationaleOffersSettings() {
        assertEquals(CameraPermissionAction.OPEN_SETTINGS, cameraPermissionAction(true, false, false, true))
    }

    @Test
    fun returningWithPermissionOpensCamera() {
        assertEquals(CameraPermissionAction.OPEN_CAMERA, cameraPermissionAction(true, true, false, true))
    }

    @Test
    fun missingCameraDoesNotRequestPermission() {
        assertEquals(CameraPermissionAction.UNAVAILABLE, cameraPermissionAction(false, false, false, false))
        assertEquals(CameraPermissionAction.UNAVAILABLE, cameraPermissionAction(false, true, false, false))
    }
}
