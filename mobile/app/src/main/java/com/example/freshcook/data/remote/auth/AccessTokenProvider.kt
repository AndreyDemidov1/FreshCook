package com.example.freshcook.data.remote.auth

import javax.inject.Inject
import javax.inject.Singleton

/** Hilt-привязка для будущей авторизации; токен пользователя не хранится в исходниках. */
fun interface AccessTokenProvider {
    /** Returns the current access token, or null when none is available. */
    fun currentAccessToken(): String?
}

/** Holds the active access token in memory for authenticated requests. */
@Singleton
class InMemoryAccessTokenProvider
    @Inject
    constructor() : AccessTokenProvider {
        @Volatile private var currentToken: String? = null

        /** Returns the current access token, or null when none is available. */
        override fun currentAccessToken(): String? = currentToken

        /** Replaces the access token held in memory. */
        fun updateAccessToken(token: String?) {
            currentToken = token?.takeIf { it.isNotBlank() }
        }
    }
