package com.example.freshcook.presentation.common

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri

/** Checks whether Android camera permission is granted. */
internal fun hasCameraPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

/** Determines the next camera-permission action from permission and denial state. */
internal fun cameraPermissionAction(
    context: Context,
    denied: Boolean,
): CameraPermissionAction =
    cameraPermissionAction(
        available = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY),
        granted = hasCameraPermission(context),
        showRationale =
            context.findActivity()?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA)
            } ?: false,
        denied = denied,
    )

/** Attempts to open the application settings for camera permission. */
internal fun openCameraSettings(context: Context): Boolean =
    runCatching {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()),
        )
    }.isSuccess

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> if (baseContext === this) null else baseContext.findActivity()
        else -> null
    }
