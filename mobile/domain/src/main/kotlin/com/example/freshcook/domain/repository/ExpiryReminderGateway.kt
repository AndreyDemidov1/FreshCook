package com.example.freshcook.domain.repository

/** Boundary for device notification permission and manual expiry checks. */
interface ExpiryReminderGateway {
    fun isAllowed(): Boolean

    fun cancelVisible()

    fun requestCheck(): String

    /** Null indicates the check has not completed within the waiting period. */
    suspend fun awaitCheck(id: String): String?
}
