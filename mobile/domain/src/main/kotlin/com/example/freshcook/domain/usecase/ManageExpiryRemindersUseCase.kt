package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.repository.ExpiryReminderGateway

/** Coordinates expiry reminder actions through the domain gateway. */
class ManageExpiryRemindersUseCase(
    private val gateway: ExpiryReminderGateway,
) {
    /** Checks whether expiry notifications are permitted. */
    fun isAllowed() = gateway.isAllowed()

    /** Dismisses currently displayed expiry notifications. */
    fun cancelVisible() = gateway.cancelVisible()

    /** Requests an immediate expiry reminder check. */
    fun requestCheck() = gateway.requestCheck()

    /** Observes the requested expiry check until its result is available. */
    suspend fun awaitCheck(id: String) = gateway.awaitCheck(id)
}
