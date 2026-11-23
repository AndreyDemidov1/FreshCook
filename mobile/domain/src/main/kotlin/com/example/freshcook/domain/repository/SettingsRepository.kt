package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AppThemeMode
import com.example.freshcook.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<UserSettings>

    suspend fun setThemeMode(mode: AppThemeMode): DomainResult<Unit>

    suspend fun setExpiryNotificationsEnabled(enabled: Boolean): DomainResult<Unit>
}
