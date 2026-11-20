package com.example.freshcook.data.remote.error

import com.example.freshcook.domain.common.DomainError
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class NetworkErrorHandlerTest {
    private val handler = NetworkErrorHandler(Json { ignoreUnknownKeys = true })

    @Test fun mapsBackendStructuredError() {
        val error =
            handler.fromHttp(
                429,
                """{"error":{"code":"RATE_LIMITED","message":"Too many requests","requestId":"abc"}}""".toResponseBody(),
            )
        assertEquals("RATE_LIMITED", error.code)
        assertEquals(429, error.status)
        assertEquals(DomainError.RateLimited, error.toDomainError())
    }

    @Test fun mapsSupabaseGatewayErrorWithoutCrashing() {
        val error = handler.fromHttp(401, """{"message":"Invalid token"}""".toResponseBody())
        assertEquals("Invalid token", error.detail)
        assertEquals(DomainError.AuthenticationRequired, error.toDomainError())
    }

    @Test fun unknownFormatStillMapsHttpStatus() {
        val failure = handler.fromHttp(500, "Internal server error".toResponseBody())
        assertTrue(failure.toDomainError() is DomainError.ExternalFailure)
    }

    @Test fun timeoutAndOfflineAreDifferentFailures() {
        assertEquals(NetworkFailure.Timeout, handler.fromThrowable(SocketTimeoutException("timed out")))
        assertEquals(NetworkFailure.Offline, handler.fromThrowable(UnknownHostException("down")))
        assertEquals(DomainError.RequestTimeout, NetworkFailure.Timeout.toDomainError())
        assertEquals(DomainError.Offline, NetworkFailure.Offline.toDomainError())
    }
}
