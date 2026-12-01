package com.example.freshcook.domain.model

/** Данные аккаунта, не зависящие от Supabase или Android. */
data class AuthUser(
    val id: String,
    val email: String,
    val displayName: String,
)
