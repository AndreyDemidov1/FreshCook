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

class SupabaseAuthInterceptorTest {
    private lateinit var server: MockWebServer
    private val token = InMemoryAccessTokenProvider()
    private val client =
        OkHttpClient
            .Builder()
            .addInterceptor(SupabaseAuthInterceptor("sb_publishable_test", token))
            .build()

    @Before fun init() {
        server = MockWebServer()
        server.start()
        token.updateAccessToken("user-jwt")
    }

    @After fun close() {
        server.close()
    }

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
