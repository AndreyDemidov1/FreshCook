package com.example.freshcook.data.remote.auth

import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** Regression tests for supabase auth interceptor. */
class SupabaseAuthInterceptorTest {
    private lateinit var server: MockWebServer
    private val token = InMemoryAccessTokenProvider()
    private val client =
        OkHttpClient
            .Builder()
            .addInterceptor(SupabaseAuthInterceptor("sb_publishable_test", token))
            .build()

    /** Initializes the supabase auth interceptor test fixture. */
    @Before fun init() {
        server = MockWebServer()
        server.start()
        token.updateAccessToken("user-jwt")
    }

    /** Releases resources created for the test. */
    @After fun close() {
        server.close()
    }

    /** Test case: catalog request contains user jwt. */
    @Test fun catalogRequestContainsUserJwt() {
        server.enqueue(
            MockResponse
                .Builder()
                .code(200)
                .body("{}")
                .build(),
        )
        send("/functions/v1/products-lookup?gtin=3017620422003")
        val request = server.takeRequest()
        assertEquals("sb_publishable_test", request.headers["apikey"])
        assertEquals("Bearer user-jwt", request.headers["Authorization"])
    }

    /** Test case: token refresh does not send expired user jwt. */
    @Test fun tokenRefreshDoesNotSendExpiredUserJwt() {
        server.enqueue(
            MockResponse
                .Builder()
                .code(200)
                .body("{}")
                .build(),
        )
        send("/auth/v1/token?grant_type=refresh_token")
        val request = server.takeRequest()
        assertEquals("sb_publishable_test", request.headers["apikey"])
        assertNull(request.headers["Authorization"])
    }

    private fun send(path: String) {
        client.newCall(Request.Builder().url(server.url(path)).build()).execute().use { }
    }
}
