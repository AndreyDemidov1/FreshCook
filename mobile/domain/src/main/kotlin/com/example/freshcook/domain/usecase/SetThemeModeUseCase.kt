package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AppThemeMode
import com.example.freshcook.domain.repository.SettingsRepository

class SetThemeModeUseCase(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(mode: AppThemeMode): DomainResult<Unit> = repository.setThemeMode(mode)
}
