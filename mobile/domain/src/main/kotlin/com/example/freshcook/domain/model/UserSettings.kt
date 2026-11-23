package com.example.freshcook.domain.model

enum class AppThemeMode { SYSTEM, LIGHT, DARK }

data class UserSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val expiryNotificationsEnabled: Boolean = true,
)
