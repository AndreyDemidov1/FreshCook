package com.example.freshcook.data.remote.auth

import okhttp3.Interceptor
import okhttp3.Response

/** apikey — только publishable, Authorization — только пользовательский JWT. */
class SupabaseAuthInterceptor(
    private val publishableKey: String,
    private val tokenProvider: AccessTokenProvider,
) : Interceptor {
    /** Adds the API key and, where appropriate, the current user token without replacing explicit authorization. */
    override fun intercept(chain: Interceptor.Chain): Response {
        val path = chain.request().url.encodedPath
        val request = chain.request().newBuilder()
        if (publishableKey.isNotBlank()) request.header("apikey", publishableKey)
        // Refresh и вход не должны отправлять старый (возможно истёкший) пользовательский JWT.
        val anonymousAuthCall =
            path in setOf("/auth/v1/token", "/auth/v1/signup", "/auth/v1/recover", "/auth/v1/resend", "/auth/v1/verify")
        // A recovery code may belong to another account. Never overwrite its explicit bearer.
        if (!anonymousAuthCall && chain.request().header("Authorization") == null) {
            tokenProvider.currentAccessToken()?.let { request.header("Authorization", "Bearer $it") }
        }
        return chain.proceed(request.build())
    }
}
