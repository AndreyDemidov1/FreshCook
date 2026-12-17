package com.example.freshcook.platform.notifications

import android.content.Context
import com.example.freshcook.domain.repository.ExpiryReminderGateway
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID

/** Android adapter for requesting and observing expiry reminder work. */
class AndroidExpiryReminderGateway(
    private val context: Context,
) : ExpiryReminderGateway {
    /** Checks whether expiry notifications are permitted. */
    override fun isAllowed() = ExpiryReminders.allowed(context)

    /** Dismisses currently displayed expiry notifications. */
    override fun cancelVisible() = ExpiryReminders.cancelVisible(context)

    /** Requests an immediate expiry reminder check. */
    override fun requestCheck() = ExpiryReminders.checkNow(context).toString()

    /** Observes the requested expiry check until its result is available. */
    override suspend fun awaitCheck(id: String): String? {
        val info =
            withTimeoutOrNull(60_000L) {
                ExpiryReminders.observeCheck(context, UUID.fromString(id)).first { it?.state?.isFinished == true }
            }
        return if (info == null) {
            null
        } else {
            info.outputData.getString(ExpiryReminders.MESSAGE) ?: "Проверка не завершилась. Попробуй ещё раз."
        }
    }
}
