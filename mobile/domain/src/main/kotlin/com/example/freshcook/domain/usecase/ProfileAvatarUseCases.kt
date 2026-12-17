package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.repository.ProfileAvatarRepository
import kotlinx.coroutines.flow.Flow

/** Observes the locally stored avatar URI for the specified account. */
class ObserveProfileAvatarUseCase(
    private val repository: ProfileAvatarRepository,
) {
    /** Observes the locally stored avatar URI for the specified account. */
    operator fun invoke(userId: String): Flow<String?> = repository.observe(userId)
}

/** Stores or removes the local avatar reference for the specified account. */
class SaveProfileAvatarUseCase(
    private val repository: ProfileAvatarRepository,
) {
    /** Stores or removes the local avatar reference for the specified account. */
    suspend operator fun invoke(
        userId: String,
        imageUri: String?,
    ): DomainResult<Unit> {
        if (userId.isBlank()) return DomainResult.Failure(DomainError.AuthenticationRequired)
        if (imageUri != null && imageUri.isBlank()) {
            return DomainResult.Failure(DomainError.InvalidInput("avatar", "Фотография не выбрана"))
        }
        return repository.save(userId, imageUri)
    }
}
