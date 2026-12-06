package com.example.freshcook.presentation.account

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.freshcook.platform.notifications.ExpiryReminders
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID

class ExpiryNotificationControls(
    val checked: Boolean,
    val blocked: Boolean,
    val toggle: (Boolean) -> Unit,
    val openSettings: () -> Unit,
    val checkNow: () -> Unit,
    val checking: Boolean = false,
    val message: String? = null,
)

@Composable
fun rememberExpiryNotificationControls(
    enabled: Boolean,
    onEnabled: (Boolean) -> Unit,
): ExpiryNotificationControls {
    if (LocalInspectionMode.current) return ExpiryNotificationControls(enabled, false, onEnabled, {}, {})
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val latestOnEnabled by rememberUpdatedState(onEnabled)
    var allowed by remember { mutableStateOf(ExpiryReminders.allowed(context)) }
    val openSettings: () -> Unit = {
        val opened =
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                )
            }.isSuccess
        if (!opened) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")),
                )
            }
        }
    }
    val request =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            allowed = granted && ExpiryReminders.allowed(context)
            latestOnEnabled(allowed)
        }
    DisposableEffect(lifecycle, context) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) allowed = ExpiryReminders.allowed(context)
            }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }
    var checkId by rememberSaveable { mutableStateOf<String?>(null) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(enabled, allowed) {
        if (!enabled || !allowed) ExpiryReminders.cancelVisible(context)
    }
    LaunchedEffect(checkId) {
        val id = checkId ?: return@LaunchedEffect
        try {
            val info =
                withTimeoutOrNull(60_000L) {
                    ExpiryReminders
                        .observeCheck(context, UUID.fromString(id))
                        .first { it?.state?.isFinished == true }
                }
            message =
                if (info == null) {
                    "Проверка запланирована. Android может отложить её выполнение."
                } else {
                    info.outputData.getString(ExpiryReminders.MESSAGE) ?: "Проверка не завершилась. Попробуй ещё раз."
                }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            message = "Не удалось проверить сроки. Попробуй ещё раз."
        }
        checkId = null
    }
    return ExpiryNotificationControls(enabled && allowed, !allowed, toggle = { value ->
        if (!value) {
            latestOnEnabled(false)
            ExpiryReminders.cancelVisible(context)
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
                checkId = ExpiryReminders.checkNow(context).toString()
            } catch (_: Exception) {
                message = "Не удалось запустить проверку. Попробуй ещё раз."
            }
        }
    }, checking = checkId != null, message = message)
}
