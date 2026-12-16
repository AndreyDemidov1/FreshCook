package com.example.freshcook.data.remote.auth

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.EmailAuthPurpose
import com.example.freshcook.domain.usecase.ChangePasswordFromEmailUseCase
import com.example.freshcook.domain.usecase.ValidateAuthUseCase
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Regression tests for supabase email auth repository. */
class SupabaseEmailAuthRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var api: SupabaseAuthApi
    private lateinit var repository: SupabaseEmailAuthRepository
    private val token = InMemoryAccessTokenProvider()

    /** Initializes the supabase email auth repository test fixture. */
    @Before fun init() {
        server = MockWebServer()
        server.start()
        token.updateAccessToken("current-account-jwt")
        val json = Json { ignoreUnknownKeys = true }
        val client =
            OkHttpClient
                .Builder()
                .addInterceptor(SupabaseAuthInterceptor("sb_publishable_test", token))
                .build()
        api =
            Retrofit
                .Builder()
                .baseUrl(server.url("/"))
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(SupabaseAuthApi::class.java)
        repository = SupabaseEmailAuthRepository(api)
    }

    /** Releases resources created for the test. */
    @After fun close() {
        server.close()
    }

    /** Test case: email requests exclude redirect and current jwt. */
    @Test fun emailRequestsExcludeRedirectAndCurrentJwt() =
        runBlocking {
            enqueue(200, "{}")
            api.signUp(SignupDto("a@example.org", "password", emptyMap()))
            enqueue(200, "{}")
            api.recover(RecoverDto("a@example.org"))
            enqueue(200, "{}")
            assertTrue(repository.resendConfirmation("a@example.org") is DomainResult.Success)
            for (endpoint in listOf("signup", "recover", "resend")) {
                val request = server.takeRequest()
                assertEquals("/auth/v1/$endpoint", request.url.encodedPath)
                assertNull(request.url.queryParameter("redirect_to"))
                assertNull(request.headers["Authorization"])
            }
        }

    /** Test case: recovery never uses or changes current account token. */
    @Test fun recoveryNeverUsesOrChangesCurrentAccountToken() =
        runBlocking {
            enqueue(200, verifiedResponse())
            val verified = repository.verifyCode("other@example.org", "012345", EmailAuthPurpose.RECOVERY) as DomainResult.Success
            val verify = server.takeRequest()
            assertEquals("/auth/v1/verify", verify.url.encodedPath)
            assertEquals("POST", verify.method)
            assertNull(verify.headers["Authorization"])
            enqueue(200, """{"id":"other","email":"other@example.org"}""")
            val change = ChangePasswordFromEmailUseCase(repository, ValidateAuthUseCase())
            assertTrue(change(verified.value, "new-password", "new-password") is DomainResult.Success)
            val request = server.takeRequest()
            assertEquals("PUT", request.method)
            assertEquals("/auth/v1/user", request.url.encodedPath)
            assertEquals("Bearer recovery-jwt", request.headers["Authorization"])
            assertEquals("current-account-jwt", token.currentAccessToken())
        }

    /** Test case: mismatched account and expired code do not authorize password form. */
    @Test fun mismatchedAccountAndExpiredCodeDoNotAuthorizePasswordForm() =
        runBlocking {
            enqueue(200, verifiedResponse())
            val purpose = EmailAuthPurpose.RECOVERY
            val failure = DomainResult.Failure(DomainError.AuthenticationRequired)
            assertEquals(failure, repository.verifyCode("wrong@example.org", "123456", purpose))
            enqueue(403, "{}")
            assertEquals(failure, repository.verifyCode("other@example.org", "123456", purpose))
            enqueue(503, "{}")
            val result = repository.verifyCode("other@example.org", "123456", purpose) as DomainResult.Failure
            assertTrue(result.error is DomainError.ExternalFailure)
        }

    private fun verifiedResponse() =
        """{"access_token":"recovery-jwt","user":{"id":"other","email":"other@example.org","email_confirmed_at":"2026-12-01T10:00:00Z"}}"""

    private fun enqueue(
        code: Int,
        body: String,
    ) {
        server.enqueue(
            MockResponse
                .Builder()
                .code(code)
                .body(body)
                .build(),
        )
    }
}
