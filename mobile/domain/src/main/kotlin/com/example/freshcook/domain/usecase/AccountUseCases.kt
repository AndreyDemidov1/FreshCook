package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AuthUser
import com.example.freshcook.domain.repository.AuthRepository

class SignInUseCase(
    private val repository: AuthRepository,
    private val validate: ValidateAuthUseCase,
) {
    suspend operator fun invoke(
        email: String,
        password: String,
    ): DomainResult<AuthUser> {
        val address =
            when (val result = validate.email(email)) {
                is DomainResult.Success -> result.value
                is DomainResult.Failure -> return result
            }
        when (val result = validate.password(password)) {
            is DomainResult.Failure -> return result
            is DomainResult.Success -> Unit
        }
        return repository.signIn(address, password)
    }
}

class RegisterUseCase(
    private val repository: AuthRepository,
    private val validate: ValidateAuthUseCase,
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
    ): DomainResult<AuthUser?> {
        val displayName =
            when (val result = validate.name(name)) {
                is DomainResult.Success -> result.value
                is DomainResult.Failure -> return result
            }
        val address =
            when (val result = validate.email(email)) {
                is DomainResult.Success -> result.value
                is DomainResult.Failure -> return result
            }
        when (val result = validate.password(password)) {
            is DomainResult.Failure -> return result
            is DomainResult.Success -> Unit
        }
        return repository.register(displayName, address, password)
    }
}

class ResetPasswordUseCase(
    private val repository: AuthRepository,
    private val validate: ValidateAuthUseCase,
) {
    suspend operator fun invoke(email: String): DomainResult<Unit> =
        when (val result = validate.email(email)) {
            is DomainResult.Success -> repository.requestPasswordReset(result.value)
            is DomainResult.Failure -> result
        }
}

class UpdateProfileNameUseCase(
    private val repository: AuthRepository,
    private val validate: ValidateAuthUseCase,
) {
    suspend operator fun invoke(name: String): DomainResult<AuthUser> =
        when (val result = validate.name(name)) {
            is DomainResult.Success -> repository.updateDisplayName(result.value)
            is DomainResult.Failure -> result
        }
}

class ObserveCurrentUserUseCase(
    private val repository: AuthRepository,
) {
    operator fun invoke() = repository.currentUser
}

class RestoreSessionUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke() = repository.restoreSession()
}

class SignOutUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke() = repository.signOut()
}

class DeleteAccountUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke() = repository.deleteAccount()
}
