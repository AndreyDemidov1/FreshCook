package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import kotlinx.coroutines.flow.Flow

/** Domain contract for account-specific local avatar references. */
interface ProfileAvatarRepository {
    /** Observes the stored avatar URI for the specified user. */
    fun observe(userId: String): Flow<String?>

    /** Stores or removes the avatar reference for the specified user. */
    suspend fun save(
        userId: String,
        imageUri: String?,
    ): DomainResult<Unit>
}
