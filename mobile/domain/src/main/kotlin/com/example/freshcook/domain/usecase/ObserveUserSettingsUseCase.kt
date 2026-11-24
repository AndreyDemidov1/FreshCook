package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.model.UserSettings
import com.example.freshcook.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveUserSettingsUseCase(
    private val repository: SettingsRepository,
) {
    operator fun invoke(): Flow<UserSettings> = repository.observeSettings()
}
