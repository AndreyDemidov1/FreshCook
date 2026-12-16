package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.model.UserSettings
import com.example.freshcook.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

/** Observes persisted user preferences as a flow. */
class ObserveUserSettingsUseCase(
    private val repository: SettingsRepository,
) {
    /** Observes persisted user preferences as a flow. */
    operator fun invoke(): Flow<UserSettings> = repository.observeSettings()
}
