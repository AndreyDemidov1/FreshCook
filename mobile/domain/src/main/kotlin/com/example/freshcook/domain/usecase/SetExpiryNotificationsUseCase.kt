package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.repository.SettingsRepository

/** Updates the preference controlling expiry notifications. */
class SetExpiryNotificationsUseCase(
    private val repository: SettingsRepository,
) {
    /** Updates the preference controlling expiry notifications. */
    suspend operator fun invoke(enabled: Boolean): DomainResult<Unit> = repository.setExpiryNotificationsEnabled(enabled)
}
