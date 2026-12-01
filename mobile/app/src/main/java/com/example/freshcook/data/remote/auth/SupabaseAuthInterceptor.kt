package com.example.freshcook.data.remote.auth

import okhttp3.Interceptor
import okhttp3.Response

/** apikey — только publishable, Authorization — только пользовательский JWT. */
class SupabaseAuthInterceptor(
    private val publishableKey: String,
    private val tokenProvider: AccessTokenProvider,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val path = chain.request().url.encodedPath
        val request = chain.request().newBuilder()
        if (publishableKey.isNotBlank()) request.header("apikey", publishableKey)
        // Refresh и вход не должны отправлять старый (возможно истёкший) пользовательский JWT.
        val anonymousAuthCall = path == "/auth/v1/token" || path == "/auth/v1/signup" || path == "/auth/v1/recover"
        if (!anonymousAuthCall) {
            tokenProvider.currentAccessToken()?.let { request.header("Authorization", "Bearer $it") }
        }
        return chain.proceed(request.build())
    }
}
