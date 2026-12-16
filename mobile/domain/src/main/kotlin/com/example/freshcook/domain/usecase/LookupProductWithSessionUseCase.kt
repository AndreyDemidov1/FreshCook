package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.repository.AuthRepository

/** Restores the session and retries at most once after an authentication failure. */
class LookupProductWithSessionUseCase(
    private val lookup: LookupProductUseCase,
    private val auth: AuthRepository,
) {
    /** Looks up a product and retries after session refresh when authentication is required. */
    suspend operator fun invoke(code: String): DomainResult<Product> {
        auth.restoreSession()
        val result = lookup(code)
        if (result is DomainResult.Failure && result.error == DomainError.AuthenticationRequired &&
            auth.currentUser.value != null && auth.refreshSession() is DomainResult.Success
        ) {
            return lookup(code)
        }
        return result
    }
}
