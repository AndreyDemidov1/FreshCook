package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.EmailAuthPurpose
import com.example.freshcook.domain.model.VerifiedEmailCode
import com.example.freshcook.domain.repository.EmailAuthRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression tests for email auth use cases. */
class EmailAuthUseCasesTest {
    private val repository = FakeEmailRepository()
    private val verify = VerifyEmailCodeUseCase(repository, ValidateAuthUseCase())
    private val change = ChangePasswordFromEmailUseCase(repository, ValidateAuthUseCase())

    /** Test case: forwards code and purpose to server. */
    @Test fun forwardsCodeAndPurposeToServer() =
        runBlocking {
            val confirmation = verify(" verified@example.org ", "012345", EmailAuthPurpose.CONFIRMATION) as DomainResult.Success
            assertEquals(EmailAuthPurpose.CONFIRMATION, confirmation.value.purpose)
            assertEquals("verified@example.org", repository.email)
            assertEquals("012345", repository.code)
            val recovery = verify("verified@example.org", "123456", EmailAuthPurpose.RECOVERY) as DomainResult.Success
            assertEquals(EmailAuthPurpose.RECOVERY, recovery.value.purpose)
            assertEquals(2, repository.verifiedCalls)
        }

    /** Test case: rejects invalid input without contacting server. */
    @Test fun rejectsInvalidInputWithoutContactingServer() =
        runBlocking {
            for (code in listOf("", "12345", "12345a", "1234567", "12345678901", "https://example.org")) {
                assertTrue(verify("verified@example.org", code, EmailAuthPurpose.RECOVERY) is DomainResult.Failure)
            }
            assertTrue(verify("invalid", "123456", EmailAuthPurpose.RECOVERY) is DomainResult.Failure)
            assertEquals(0, repository.verifiedCalls)
        }

    /** Test case: confirmation cannot be used for password change. */
    @Test fun confirmationCannotBeUsedForPasswordChange() =
        runBlocking {
            val result = verify("verified@example.org", "123456", EmailAuthPurpose.CONFIRMATION) as DomainResult.Success
            assertEquals(
                DomainResult.Failure(DomainError.AuthenticationRequired),
                change(result.value, "new-password", "new-password"),
            )
            assertEquals(0, repository.passwordCalls)
        }

    /** Test case: validates password and confirmation before sending recovery token. */
    @Test fun validatesPasswordAndConfirmationBeforeSendingRecoveryToken() =
        runBlocking {
            val recovery = verify("verified@example.org", "123456", EmailAuthPurpose.RECOVERY) as DomainResult.Success
            assertTrue(change(recovery.value, "short", "short") is DomainResult.Failure)
            assertTrue(change(recovery.value, "new-password", "different") is DomainResult.Failure)
            assertEquals(0, repository.passwordCalls)
            assertTrue(change(recovery.value, "new-password", "new-password") is DomainResult.Success)
            assertEquals("isolated-token", repository.passwordToken)
            assertEquals(1, repository.passwordCalls)
        }

    /** Test case: propagates network failure and validates resend email. */
    @Test fun propagatesNetworkFailureAndValidatesResendEmail() =
        runBlocking {
            repository.error = DomainError.Offline
            assertEquals(
                DomainResult.Failure(DomainError.Offline),
                verify("verified@example.org", "123456", EmailAuthPurpose.RECOVERY),
            )
            val resend = ResendConfirmationUseCase(repository, ValidateAuthUseCase())
            assertTrue(resend("invalid") is DomainResult.Failure)
            assertTrue(resend(" verified@example.org ") is DomainResult.Success)
            assertEquals("verified@example.org", repository.resentEmail)
        }

    /** Test double for email repository operations. */
    private class FakeEmailRepository : EmailAuthRepository {
        var error: DomainError? = null
        var verifiedCalls = 0
        var email: String? = null
        var code: String? = null
        var passwordCalls = 0
        var passwordToken: String? = null
        var resentEmail: String? = null

        /** Verifies the email OTP for the specified authentication purpose. */
        override suspend fun verifyCode(
            email: String,
            code: String,
            purpose: EmailAuthPurpose,
        ): DomainResult<VerifiedEmailCode> {
            verifiedCalls++
            this.email = email
            this.code = code
            return error?.let { DomainResult.Failure(it) } ?: DomainResult.Success(VerifiedEmailCode(purpose, email, "isolated-token"))
        }

        /** Updates the password using the supplied authorization context. */
        override suspend fun changePassword(
            accessToken: String,
            password: String,
        ): DomainResult<Unit> {
            passwordCalls++
            passwordToken = accessToken
            return DomainResult.Success(Unit)
        }

        /** Requests a replacement signup confirmation email. */
        override suspend fun resendConfirmation(email: String): DomainResult<Unit> {
            resentEmail = email
            return DomainResult.Success(Unit)
        }
    }
}
