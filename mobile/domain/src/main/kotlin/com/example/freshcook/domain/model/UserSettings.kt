package com.example.freshcook.domain.model

/** Supported application theme preferences. */
enum class AppThemeMode { SYSTEM, LIGHT, DARK }

/** Domain model of user theme and notification preferences. */
data class UserSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val expiryNotificationsEnabled: Boolean = true,
)
