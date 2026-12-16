package com.example.freshcook.domain.repository

/** Boundary for device notification permission and manual expiry checks. */
interface ExpiryReminderGateway {
    /** Checks whether expiry notifications are permitted. */
    fun isAllowed(): Boolean

    /** Dismisses currently displayed expiry notifications. */
    fun cancelVisible()

    /** Requests an immediate expiry reminder check. */
    fun requestCheck(): String

    /** Null indicates the check has not completed within the waiting period. */
    suspend fun awaitCheck(id: String): String?
}
