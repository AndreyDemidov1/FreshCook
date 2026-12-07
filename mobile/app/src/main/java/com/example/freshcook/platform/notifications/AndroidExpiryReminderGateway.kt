package com.example.freshcook.platform.notifications

import android.content.Context
import com.example.freshcook.domain.repository.ExpiryReminderGateway
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID

class AndroidExpiryReminderGateway(
    private val context: Context,
) : ExpiryReminderGateway {
    override fun isAllowed() = ExpiryReminders.allowed(context)

    override fun cancelVisible() = ExpiryReminders.cancelVisible(context)

    override fun requestCheck() = ExpiryReminders.checkNow(context).toString()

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
