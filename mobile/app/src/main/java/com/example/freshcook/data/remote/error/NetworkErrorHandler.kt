package com.example.freshcook.data.remote.error

import com.example.freshcook.data.remote.dto.ApiErrorDto
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.ResponseBody
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Единая классификация сетевых ошибок, в том числе нестандартных ответов шлюза. */
class NetworkErrorHandler(
    private val json: Json,
) {
    /** Classifies an HTTP failure using its status and response body. */
    fun fromHttp(
        status: Int,
        body: ResponseBody?,
    ): NetworkFailure.Http {
        val raw = runCatching { body?.string() }.getOrNull()
        val typed = runCatching { json.decodeFromString<ApiErrorDto>(raw ?: "") }.getOrNull()
        if (typed != null) {
            return NetworkFailure.Http(status, typed.error.code, typed.error.message)
        }
        val pair =
            runCatching {
                val parsed = json.parseToJsonElement(raw ?: "").jsonObject
                val nested = parsed["error"]?.let { runCatching { it.jsonObject }.getOrNull() }
                val code =
                    nested?.get("code")?.jsonPrimitive?.contentOrNull
                        ?: parsed["code"]?.jsonPrimitive?.contentOrNull
                val message =
                    nested?.get("message")?.jsonPrimitive?.contentOrNull
                        ?: parsed["message"]?.jsonPrimitive?.contentOrNull
                code to message
            }.getOrNull()
        return NetworkFailure.Http(status = status, code = pair?.first, detail = pair?.second)
    }

    /** Classifies an exception raised during a network operation. */
    fun fromThrowable(throwable: Throwable): NetworkFailure =
        when (throwable) {
            is SocketTimeoutException -> NetworkFailure.Timeout
            is UnknownHostException, is ConnectException, is NoRouteToHostException -> NetworkFailure.Offline
            is SerializationException, is IllegalArgumentException -> NetworkFailure.MalformedResponse
            is IOException -> NetworkFailure.ConnectionFailed
            else -> NetworkFailure.MalformedResponse
        }
}
