package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AuthUser
import com.example.freshcook.domain.repository.AuthRepository

/** Validates credentials and requests authentication. */
class SignInUseCase(
    private val repository: AuthRepository,
    private val validate: ValidateAuthUseCase,
) {
    /** Validates credentials and requests authentication. */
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

/** Validates registration data and requests account creation. */
class RegisterUseCase(
    private val repository: AuthRepository,
    private val validate: ValidateAuthUseCase,
) {
    /** Validates registration data and requests account creation. */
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

/** Validates the email and requests a password recovery message. */
class ResetPasswordUseCase(
    private val repository: AuthRepository,
    private val validate: ValidateAuthUseCase,
) {
    /** Validates the email and requests a password recovery message. */
    suspend operator fun invoke(email: String): DomainResult<Unit> =
        when (val result = validate.email(email)) {
            is DomainResult.Success -> repository.requestPasswordReset(result.value)
            is DomainResult.Failure -> result
        }
}

/** Validates the display name and requests a profile update. */
class UpdateProfileNameUseCase(
    private val repository: AuthRepository,
    private val validate: ValidateAuthUseCase,
) {
    /** Validates the display name and requests a profile update. */
    suspend operator fun invoke(name: String): DomainResult<AuthUser> =
        when (val result = validate.name(name)) {
            is DomainResult.Success -> repository.updateDisplayName(result.value)
            is DomainResult.Failure -> result
        }
}

/** Exposes the current user state; null denotes an unauthenticated session. */
class ObserveCurrentUserUseCase(
    private val repository: AuthRepository,
) {
    /** Exposes the current user state; null denotes an unauthenticated session. */
    operator fun invoke() = repository.currentUser
}

/** Requests restoration of the saved authentication session. */
class RestoreSessionUseCase(
    private val repository: AuthRepository,
) {
    /** Requests restoration of the saved authentication session. */
    suspend operator fun invoke() = repository.restoreSession()
}

/** Requests sign-out through the authentication repository. */
class SignOutUseCase(
    private val repository: AuthRepository,
) {
    /** Requests sign-out through the authentication repository. */
    suspend operator fun invoke() = repository.signOut()
}

/** Requests deletion of the authenticated account. */
class DeleteAccountUseCase(
    private val repository: AuthRepository,
) {
    /** Requests deletion of the authenticated account. */
    suspend operator fun invoke() = repository.deleteAccount()
}
