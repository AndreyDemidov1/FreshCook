package com.example.freshcook.data.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AppThemeMode
import com.example.freshcook.domain.model.UserSettings
import com.example.freshcook.domain.repository.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

/** DataStore-backed implementation of the settings repository contract. */
class DataStoreSettingsRepository
    @Inject
    constructor(
        private val store: DataStore<Preferences>,
    ) : SettingsRepository {
        private val themeKey = stringPreferencesKey("theme_mode")
        private val notificationsKey = booleanPreferencesKey("expiry_notifications_enabled")

        /** Observes changes to stored user preferences. */
        override fun observeSettings(): Flow<UserSettings> =
            store.data
                .catch { error ->
                    if (error is IOException) emit(emptyPreferences()) else throw error
                }.map { preferences ->
                    UserSettings(
                        themeMode =
                            preferences[themeKey]?.let { raw ->
                                AppThemeMode.entries.firstOrNull { it.name == raw }
                            } ?: AppThemeMode.SYSTEM,
                        expiryNotificationsEnabled = preferences[notificationsKey] ?: true,
                    )
                }

        /** Persists the selected theme mode. */
        override suspend fun setThemeMode(mode: AppThemeMode): DomainResult<Unit> =
            storeWrite {
                store.edit { it[themeKey] = mode.name }
            }

        /** Persists whether expiry notifications are enabled. */
        override suspend fun setExpiryNotificationsEnabled(enabled: Boolean): DomainResult<Unit> =
            storeWrite {
                store.edit { it[notificationsKey] = enabled }
            }

        private suspend fun storeWrite(operation: suspend () -> Unit): DomainResult<Unit> =
            try {
                operation()
                DomainResult.Success(Unit)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: IOException) {
                DomainResult.Failure(DomainError.StorageFailure(error.message ?: "Не удалось сохранить настройки"))
            }
    }
