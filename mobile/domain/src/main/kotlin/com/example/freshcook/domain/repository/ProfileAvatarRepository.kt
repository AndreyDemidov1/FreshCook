package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import kotlinx.coroutines.flow.Flow

interface ProfileAvatarRepository {
    fun observe(userId: String): Flow<String?>

    suspend fun save(
        userId: String,
        imageUri: String?,
    ): DomainResult<Unit>
}
