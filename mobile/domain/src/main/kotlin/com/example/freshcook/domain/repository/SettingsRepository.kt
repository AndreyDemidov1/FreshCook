package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AppThemeMode
import com.example.freshcook.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

/** Domain contract for persisted theme and notification preferences. */
interface SettingsRepository {
    /** Observes changes to stored user preferences. */
    fun observeSettings(): Flow<UserSettings>

    /** Persists the selected theme mode. */
    suspend fun setThemeMode(mode: AppThemeMode): DomainResult<Unit>

    /** Persists whether expiry notifications are enabled. */
    suspend fun setExpiryNotificationsEnabled(enabled: Boolean): DomainResult<Unit>
}
