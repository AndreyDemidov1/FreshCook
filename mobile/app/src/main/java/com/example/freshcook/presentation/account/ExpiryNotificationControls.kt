package com.example.freshcook.presentation.account

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalResources
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.freshcook.R
import com.example.freshcook.di.HardwareDependencies
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CancellationException

/** Callbacks and state used to manage the expiry notification permission and preference. */
class ExpiryNotificationControls(
    val checked: Boolean,
    val blocked: Boolean,
    val toggle: (Boolean) -> Unit,
    val openSettings: () -> Unit,
    val checkNow: () -> Unit,
    val checking: Boolean = false,
    val message: String? = null,
)

/** Remembers expiry notification UI controls and Android permission interactions. */
@Composable
fun rememberExpiryNotificationControls(
    enabled: Boolean,
    onEnabled: (Boolean) -> Unit,
): ExpiryNotificationControls {
    val texts = LocalResources.current
    if (LocalInspectionMode.current) return ExpiryNotificationControls(enabled, false, onEnabled, {}, {})
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val reminders =
        remember(context) {
            EntryPointAccessors.fromApplication(context.applicationContext, HardwareDependencies::class.java).manageExpiryReminders()
        }
    val latestOnEnabled by rememberUpdatedState(onEnabled)
    var allowed by remember { mutableStateOf(reminders.isAllowed()) }
    val openSettings: () -> Unit = {
        val opened =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                    )
                }.isSuccess
            } else {
                false
            }
        if (!opened) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()),
                )
            }
        }
    }
    val request =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            allowed = granted && reminders.isAllowed()
            latestOnEnabled(allowed)
        }
    DisposableEffect(lifecycle, context) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) allowed = reminders.isAllowed()
            }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }
    var checkId by rememberSaveable { mutableStateOf<String?>(null) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(enabled, allowed) {
        if (!enabled || !allowed) reminders.cancelVisible()
    }
    LaunchedEffect(checkId) {
        val id = checkId ?: return@LaunchedEffect
        try {
            message = reminders.awaitCheck(id) ?: texts.getString(R.string.proverka_zaplanirovana_android_mozhet)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            message = texts.getString(R.string.ne_udalos_proverit_sroki)
        }
        checkId = null
    }
    return ExpiryNotificationControls(enabled && allowed, !allowed, toggle = { value ->
        if (!value) {
            latestOnEnabled(false)
            reminders.cancelVisible()
        } else if (allowed) {
            latestOnEnabled(true)
        } else if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            request.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            openSettings()
        }
    }, openSettings = openSettings, checkNow = {
        if (checkId == null) {
            message = null
            try {
                checkId = reminders.requestCheck()
            } catch (_: Exception) {
                message = texts.getString(R.string.ne_udalos_zapustit_proverku)
            }
        }
    }, checking = checkId != null, message = message)
}
