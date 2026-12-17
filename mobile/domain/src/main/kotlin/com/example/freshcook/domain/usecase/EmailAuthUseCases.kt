package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.EMAIL_CODE_LENGTH
import com.example.freshcook.domain.model.EmailAuthPurpose
import com.example.freshcook.domain.model.VerifiedEmailCode
import com.example.freshcook.domain.repository.EmailAuthRepository

/** Validates email and the numeric OTP before verifying the code for its requested purpose. */
class VerifyEmailCodeUseCase(
    private val repository: EmailAuthRepository,
    private val validate: ValidateAuthUseCase,
) {
    /** Validates email and the numeric OTP before verifying the code for its requested purpose. */
    suspend operator fun invoke(
        email: String,
        code: String,
        purpose: EmailAuthPurpose,
    ): DomainResult<VerifiedEmailCode> {
        val address =
            when (val result = validate.email(email)) {
                is DomainResult.Success -> result.value
                is DomainResult.Failure -> return result
            }
        val token = code.trim()
        if (token.length != EMAIL_CODE_LENGTH || token.any { it !in '0'..'9' }) {
            return DomainResult.Failure(DomainError.InvalidInput("code", "Введи код из письма ($EMAIL_CODE_LENGTH цифр)"))
        }
        return repository.verifyCode(address, token, purpose)
    }
}

/** Checks the recovery purpose and matching passwords before changing the password with the recovery token. */
class ChangePasswordFromEmailUseCase(
    private val repository: EmailAuthRepository,
    private val validate: ValidateAuthUseCase,
) {
    /** Checks the recovery purpose and matching passwords before changing the password with the recovery token. */
    suspend operator fun invoke(
        verified: VerifiedEmailCode,
        password: String,
        confirmation: String,
    ): DomainResult<Unit> {
        if (verified.purpose != EmailAuthPurpose.RECOVERY) {
            return DomainResult.Failure(DomainError.AuthenticationRequired)
        }
        when (val result = validate.password(password)) {
            is DomainResult.Failure -> return result
            is DomainResult.Success -> Unit
        }
        if (password != confirmation) {
            return DomainResult.Failure(DomainError.InvalidInput("confirmation", "Пароли не совпадают"))
        }
        return repository.changePassword(verified.accessToken, password)
    }
}

/** Validates the email before requesting a new confirmation code. */
class ResendConfirmationUseCase(
    private val repository: EmailAuthRepository,
    private val validate: ValidateAuthUseCase,
) {
    /** Validates the email before requesting a new confirmation code. */
    suspend operator fun invoke(email: String): DomainResult<Unit> =
        when (val result = validate.email(email)) {
            is DomainResult.Success -> repository.resendConfirmation(result.value)
            is DomainResult.Failure -> result
        }
}
