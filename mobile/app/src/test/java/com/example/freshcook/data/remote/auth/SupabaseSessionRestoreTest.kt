package com.example.freshcook.data.remote.auth

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Regression tests for supabase session restore. */
class SupabaseSessionRestoreTest {
    private lateinit var server: MockWebServer
    private lateinit var repository: SupabaseAuthRepository
    private lateinit var store: FakeStore
    private val token = InMemoryAccessTokenProvider()

    /** Initializes the supabase session restore test fixture. */
    @Before fun init() {
        server = MockWebServer()
        server.start()
        store = FakeStore(StoredSession("old-jwt", "old-refresh", 1, "u1", "a@example.org", "Анна"))
        val json = Json { ignoreUnknownKeys = true }
        val client =
            OkHttpClient
                .Builder()
                .addInterceptor(SupabaseAuthInterceptor("sb_publishable_test", token))
                .build()
        val api =
            Retrofit
                .Builder()
                .baseUrl(server.url("/"))
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(SupabaseAuthApi::class.java)
        repository = SupabaseAuthRepository(api, store, token, json)
    }

    /** Releases resources created for the test. */
    @After fun close() {
        server.close()
    }

    /** Test case: expired session persists rotated tokens. */
    @Test fun expiredSessionPersistsRotatedTokens() {
        runBlocking {
            enqueue(200, """{"access_token":"new-jwt","refresh_token":"new-refresh","expires_in":3600}""")
            assertTrue(repository.restoreSession() is DomainResult.Success)
            assertEquals("new-refresh", store.session?.refreshToken)
            assertEquals("new-jwt", token.currentAccessToken())
            assertEquals("u1", repository.currentUser.value?.id)
            assertTrue(repository.restoreSession() is DomainResult.Success)
            assertEquals(1, server.requestCount)
        }
    }

    /** Test case: temporary failure preserves session and allows retry. */
    @Test fun temporaryFailurePreservesSessionAndAllowsRetry() {
        runBlocking {
            enqueue(503, "{}")
            assertTrue(repository.restoreSession() is DomainResult.Failure)
            assertEquals("old-refresh", store.session?.refreshToken)
            assertNotNull(repository.currentUser.value)
            assertNull(token.currentAccessToken())
            enqueue(200, """{"access_token":"new-jwt","refresh_token":"new-refresh","expires_in":3600}""")
            assertTrue(repository.restoreSession() is DomainResult.Success)
            assertEquals("new-refresh", store.session?.refreshToken)
        }
    }

    /** Test case: server error does not revoke session even with misleading error code. */
    @Test fun serverErrorDoesNotRevokeSessionEvenWithMisleadingErrorCode() {
        runBlocking {
            enqueue(503, """{"code":"session_not_found"}""")
            val result = repository.restoreSession() as DomainResult.Failure
            assertEquals(DomainError.ExternalFailure("Сервер временно недоступен. Повтори попытку позднее"), result.error)
            assertEquals("old-refresh", store.session?.refreshToken)
        }
    }

    /** Test case: login server failure can be retried. */
    @Test fun loginServerFailureCanBeRetried() {
        runBlocking {
            enqueue(502, "Bad Gateway")
            val result = repository.signIn("a@example.org", "password") as DomainResult.Failure
            assertEquals(DomainError.ExternalFailure("Сервер временно недоступен. Повтори попытку позднее"), result.error)
            enqueue(
                200,
                """{"access_token":"jwt","refresh_token":"refresh","user":{"id":"u1","email":"a@example.org"}}""",
            )
            assertTrue(repository.signIn("a@example.org", "password") is DomainResult.Success)
        }
    }

    /** Test case: unconfirmed email requires confirmation without replacing session. */
    @Test fun unconfirmedEmailRequiresConfirmationWithoutReplacingSession() {
        runBlocking {
            enqueue(400, """{"error_code":"email_not_confirmed"}""")
            val result = repository.signIn("a@example.org", "password") as DomainResult.Failure
            assertEquals(DomainError.EmailNotConfirmed, result.error)
            assertEquals("old-refresh", store.session?.refreshToken)
        }
    }

    /** Test case: invalid credentials do not require email confirmation. */
    @Test fun invalidCredentialsDoNotRequireEmailConfirmation() {
        runBlocking {
            enqueue(400, """{"error_code":"invalid_credentials"}""")
            val result = repository.signIn("a@example.org", "password") as DomainResult.Failure
            assertTrue(result.error is DomainError.ExternalFailure)
        }
    }

    /** Test case: server failure does not require email confirmation. */
    @Test fun serverFailureDoesNotRequireEmailConfirmation() {
        runBlocking {
            enqueue(503, """{"error_code":"email_not_confirmed"}""")
            val result = repository.signIn("a@example.org", "password") as DomainResult.Failure
            assertTrue(result.error is DomainError.ExternalFailure)
        }
    }

    /** Test case: revoked session requires new login. */
    @Test fun revokedSessionRequiresNewLogin() {
        runBlocking {
            enqueue(400, """{"code":"refresh_token_not_found","message":"Invalid Refresh Token"}""")
            assertTrue(repository.restoreSession() is DomainResult.Failure)
            assertNull(store.session)
            assertNull(repository.currentUser.value)
            assertNull(token.currentAccessToken())
        }
    }

    /** Test case: logout only revokes current session. */
    @Test fun logoutOnlyRevokesCurrentSession() {
        runBlocking {
            store.session = store.session?.copy(expiresAt = System.currentTimeMillis() / 1000 + 3600)
            assertTrue(repository.restoreSession() is DomainResult.Success)
            enqueue(204, "")
            assertTrue(repository.signOut() is DomainResult.Success)
            assertEquals("local", server.takeRequest().url.queryParameter("scope"))
            assertNull(store.session)
        }
    }

    private fun enqueue(
        status: Int,
        body: String,
    ) {
        server.enqueue(
            MockResponse
                .Builder()
                .code(status)
                .body(body)
                .build(),
        )
    }

    /** Test double for store operations. */
    private class FakeStore(
        var session: StoredSession?,
    ) : SessionStore {
        /** Reads the stored session, if available. */
        override fun read(): StoredSession? = session

        /** Persists session information. */
        override fun write(session: StoredSession) {
            this.session = session
        }

        /** Removes stored session information. */
        override fun clear() {
            session = null
        }
    }
}
