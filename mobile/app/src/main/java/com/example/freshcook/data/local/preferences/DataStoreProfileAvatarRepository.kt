package com.example.freshcook.data.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.repository.ProfileAvatarRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

/** DataStore-backed implementation of the profile avatar repository contract. */
class DataStoreProfileAvatarRepository
    @Inject
    constructor(
        private val store: DataStore<Preferences>,
    ) : ProfileAvatarRepository {
        private fun key(userId: String) = stringPreferencesKey("profile_avatar_$userId")

        /** Observes the stored avatar URI for the specified user. */
        override fun observe(userId: String): Flow<String?> =
            store.data
                .catch { error ->
                    if (error is IOException) emit(emptyPreferences()) else throw error
                }.map { it[key(userId)] }
                .distinctUntilChanged()

        /** Stores or removes the avatar URI for the specified user. */
        override suspend fun save(
            userId: String,
            imageUri: String?,
        ): DomainResult<Unit> =
            try {
                store.edit { preferences ->
                    val key = key(userId)
                    if (imageUri == null) preferences.remove(key) else preferences[key] = imageUri
                }
                DomainResult.Success(Unit)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: IOException) {
                DomainResult.Failure(DomainError.StorageFailure("Не удалось сохранить фотографию профиля"))
            }
    }
