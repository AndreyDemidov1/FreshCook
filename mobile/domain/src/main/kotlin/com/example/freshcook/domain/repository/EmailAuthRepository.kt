package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.EmailAuthPurpose
import com.example.freshcook.domain.model.VerifiedEmailCode

/** Email credentials are deliberately isolated from the normal signed-in session. */
interface EmailAuthRepository {
    suspend fun verifyCode(
        email: String,
        code: String,
        purpose: EmailAuthPurpose,
    ): DomainResult<VerifiedEmailCode>

    suspend fun changePassword(
        accessToken: String,
        password: String,
    ): DomainResult<Unit>

    suspend fun resendConfirmation(email: String): DomainResult<Unit>
}
