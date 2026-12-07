package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.repository.ExpiryReminderGateway

class ManageExpiryRemindersUseCase(
    private val gateway: ExpiryReminderGateway,
) {
    fun isAllowed() = gateway.isAllowed()

    fun cancelVisible() = gateway.cancelVisible()

    fun requestCheck() = gateway.requestCheck()

    suspend fun awaitCheck(id: String) = gateway.awaitCheck(id)
}
