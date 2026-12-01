package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.repository.SettingsRepository

class SetExpiryNotificationsUseCase(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(enabled: Boolean): DomainResult<Unit> = repository.setExpiryNotificationsEnabled(enabled)
}
