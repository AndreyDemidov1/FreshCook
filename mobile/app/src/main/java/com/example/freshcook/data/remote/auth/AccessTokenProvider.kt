package com.example.freshcook.data.remote.auth

import javax.inject.Inject
import javax.inject.Singleton

/** Hilt-привязка для будущей авторизации; токен пользователя не хранится в исходниках. */
fun interface AccessTokenProvider {
    fun currentAccessToken(): String?
}

@Singleton
class InMemoryAccessTokenProvider
    @Inject
    constructor() : AccessTokenProvider {
        @Volatile private var currentToken: String? = null

        override fun currentAccessToken(): String? = currentToken

        fun updateAccessToken(token: String?) {
            currentToken = token?.takeIf { it.isNotBlank() }
        }
    }
