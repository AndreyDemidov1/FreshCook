package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.EmailAuthPurpose
import com.example.freshcook.domain.model.VerifiedEmailCode

/** Email credentials are deliberately isolated from the normal signed-in session. */
interface EmailAuthRepository {
    /** Verifies the email OTP for the specified authentication purpose. */
    suspend fun verifyCode(
        email: String,
        code: String,
        purpose: EmailAuthPurpose,
    ): DomainResult<VerifiedEmailCode>

    /** Changes the password with the supplied recovery access token, not the current application session. */
    suspend fun changePassword(
        accessToken: String,
        password: String,
    ): DomainResult<Unit>

    /** Requests a replacement signup confirmation email. */
    suspend fun resendConfirmation(email: String): DomainResult<Unit>
}
