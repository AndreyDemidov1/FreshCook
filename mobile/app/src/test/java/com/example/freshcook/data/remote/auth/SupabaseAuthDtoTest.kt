package com.example.freshcook.data.remote.auth

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Regression tests for supabase auth DTO. */
class SupabaseAuthDtoTest {
    private val json = Json { ignoreUnknownKeys = true }

    /** Test case: parses password grant and metadata. */
    @Test fun parsesPasswordGrantAndMetadata() {
        val response =
            json.decodeFromString<AuthResponseDto>(
                """{"access_token":"jwt","refresh_token":"refresh","expires_in":3600,"user":
            {"id":"u1","email":"a@example.org","user_metadata":{"display_name":"Анна","email_verified":true}}}""",
            )
        assertEquals("jwt", response.accessToken)
        assertEquals(
            "Анна",
            response.user!!
                .metadata["display_name"]!!
                .jsonPrimitive.content,
        )
    }

    /** Test case: signup may require email confirmation. */
    @Test fun signupMayRequireEmailConfirmation() {
        val response = json.decodeFromString<AuthResponseDto>("""{"id":"u2","email":"a@example.org"}""")
        assertNull(response.accessToken)
        assertNull(response.refreshToken)
    }
}
