package com.example.freshcook.domain.model

const val EMAIL_CODE_LENGTH = 6

/** Distinguishes signup confirmation from password recovery. */
enum class EmailAuthPurpose { CONFIRMATION, RECOVERY }

/** Credentials returned by the verification endpoint, kept only in memory. */
class VerifiedEmailCode(
    val purpose: EmailAuthPurpose,
    val email: String,
    internal val accessToken: String,
)
