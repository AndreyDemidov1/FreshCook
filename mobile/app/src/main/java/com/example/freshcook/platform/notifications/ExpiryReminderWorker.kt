package com.example.freshcook.platform.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.freshcook.R
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.usecase.GetExpiringProductsUseCase
import com.example.freshcook.domain.usecase.ObserveUserSettingsUseCase
import com.example.freshcook.presentation.MainActivity
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.TimeUnit

/** Hilt entry point exposing the domain operations needed by the expiry reminder worker. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface ExpiryReminderDependencies {
    /** Exposes get expiring products to the Android entry point. */
    fun getExpiringProducts(): GetExpiringProductsUseCase

    /** Exposes observe user settings to the Android entry point. */
    fun observeUserSettings(): ObserveUserSettingsUseCase
}

/** Coordinates WorkManager scheduling and Android expiry notifications. */
object ExpiryReminders {
    const val CHANNEL_ID = "expiry_reminders"
    private const val PERIODIC = "freshcook-expiry-daily"
    private const val IMMEDIATE = "freshcook-expiry-now"
    const val NOTIFICATION_ID = 2001
    internal const val MANUAL = "manual"
    internal const val MESSAGE = "message"

    /** Creates the notification channel used for expiry reminders. */
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Сроки годности", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Напоминания об истекающих и истёкших сроках продуктов"
                },
            )
        }
    }

    /** Schedules recurring expiry reminder work. */
    fun schedule(context: Context) {
        createChannel(context)
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<ExpiryReminderWorker>(1, TimeUnit.DAYS).build(),
        )
    }

    /** Enqueues an immediate expiry check and returns its work identifier. */
    fun checkNow(context: Context): UUID {
        val request =
            OneTimeWorkRequestBuilder<ExpiryReminderWorker>()
                .setInputData(workDataOf(MANUAL to true))
                .build()
        WorkManager.getInstance(context).enqueueUniqueWork(IMMEDIATE, ExistingWorkPolicy.REPLACE, request)
        return request.id
    }

    /** Observes the work identified by the requested check ID. */
    fun observeCheck(
        context: Context,
        id: UUID,
    ) = WorkManager.getInstance(context).getWorkInfoByIdFlow(id)

    /** Checks Android notification availability. */
    fun allowed(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        return Build.VERSION.SDK_INT < 26 ||
            context.getSystemService(NotificationManager::class.java)?.getNotificationChannel(CHANNEL_ID)?.importance !=
            NotificationManager.IMPORTANCE_NONE
    }

    /** Dismisses currently displayed expiry notifications. */
    fun cancelVisible(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }
}

/** WorkManager executes approximately once a day, including after process death or reboot. */
class ExpiryReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    /** Runs the expiry reminder worker. */
    @Suppress("MissingPermission")
    override suspend fun doWork(): Result {
        val context = applicationContext
        val manual = inputData.getBoolean(ExpiryReminders.MANUAL, false)

        fun completed(message: String) = Result.success(workDataOf(ExpiryReminders.MESSAGE to message))

        fun failed() =
            if (manual) {
                Result.failure(workDataOf(ExpiryReminders.MESSAGE to "Не удалось проверить сроки. Попробуй ещё раз."))
            } else {
                Result.retry()
            }
        return try {
            val dependencies = EntryPointAccessors.fromApplication(context, ExpiryReminderDependencies::class.java)
            if (!dependencies.observeUserSettings()().first().expiryNotificationsEnabled || !ExpiryReminders.allowed(context)) {
                ExpiryReminders.cancelVisible(context)
                return completed("Напоминания выключены или запрещены в системных настройках.")
            }
            val result = dependencies.getExpiringProducts()(warningDays = 3)
            val batches = (result as? DomainResult.Success)?.value ?: return failed()
            if (batches.expiring.isEmpty() && batches.expired.isEmpty()) {
                ExpiryReminders.cancelVisible(context)
                context
                    .getSharedPreferences("expiry_reminder_history", Context.MODE_PRIVATE)
                    .edit { remove("last_signature") }
                return completed("Нет просроченных продуктов и продуктов со сроком в ближайшие 3 дня.")
            }
            val summary = "Срок истекает в течение 3 дней: ${batches.expiring.size}. Просрочено: ${batches.expired.size}."
            // Only background work suppresses duplicate reminders. A manual check always reports its result.
            val signature = "${LocalDate.now()}:${(batches.expiring + batches.expired).joinToString { "${it.id}:${it.expiryDate}" }}"
            val preferences = context.getSharedPreferences("expiry_reminder_history", Context.MODE_PRIVATE)
            if (!shouldPostExpiryReminder(manual, preferences.getString("last_signature", null), signature)) return Result.success()
            ExpiryReminders.createChannel(context)
            val open =
                PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
            val notification =
                NotificationCompat
                    .Builder(context, ExpiryReminders.CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_bell)
                    .setContentTitle("FreshCook — проверь сроки годности")
                    .setContentText(summary)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(summary))
                    .setContentIntent(open)
                    .setAutoCancel(true)
                    .setOnlyAlertOnce(false)
                    .build()
            if (dependencies.observeUserSettings()().first().expiryNotificationsEnabled && ExpiryReminders.allowed(context)) {
                NotificationManagerCompat.from(context).notify(ExpiryReminders.NOTIFICATION_ID, notification)
                preferences.edit { putString("last_signature", signature) }
                completed(summary)
            } else {
                completed("Напоминания выключены или запрещены в системных настройках.")
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: SecurityException) {
            completed("Нет разрешения на отправку уведомлений.")
        } catch (_: Exception) {
            failed()
        }
    }
}
