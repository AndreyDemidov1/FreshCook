package com.example.freshcook.presentation.ui.gallery

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.freshcook.domain.model.AuthUser
import com.example.freshcook.domain.model.UserSettings
import com.example.freshcook.presentation.account.LoginScreen
import com.example.freshcook.presentation.account.ProfileScreen
import com.example.freshcook.presentation.account.RegisterScreen
import com.example.freshcook.presentation.account.SettingsScreen
import com.example.freshcook.presentation.calendar.CalendarScreen
import com.example.freshcook.presentation.calendar.MealPlanScreen
import com.example.freshcook.presentation.products.AddProductScreen
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Preview(name = "Вход", widthDp = 390, showBackground = true)
@Composable
private fun LoginPreview() {
    FreshCookTheme(darkTheme = false) {
        LoginScreen(false, {}, {}, { _, _ -> }, {}, {}, false, emptyMap(), {})
    }
}

@Preview(name = "Регистрация", widthDp = 390, showBackground = true)
@Composable
private fun RegisterPreview() {
    FreshCookTheme(darkTheme = false) {
        RegisterScreen(false, {}, {}, { _, _, _ -> }, false, emptyMap(), {})
    }
}

@Preview(name = "Профиль", widthDp = 390, showBackground = true)
@Composable
private fun ProfilePreview() {
    FreshCookTheme(darkTheme = false) {
        ProfileScreen(AuthUser("id", "anna@example.com", "Анна"), false, {}, {}, {}, {}, {}, {}, {}, {}, false, {})
    }
}

@Preview(name = "Настройки · тёмная", widthDp = 390, showBackground = true)
@Composable
private fun SettingsPreview() {
    FreshCookTheme(darkTheme = true) {
        SettingsScreen(UserSettings(), true, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Добавление продукта", widthDp = 390, showBackground = true)
@Composable
private fun AddProductPreview() {
    FreshCookTheme(darkTheme = false) {
        AddProductScreen(false, {}, {}, {}, {}, { _, _, _, _, _, _, _, _, _ -> }, false, emptyMap(), {})
    }
}

@Preview(name = "Календарь", widthDp = 390, showBackground = true)
@Composable
private fun CalendarPreview() {
    FreshCookTheme(darkTheme = false) {
        CalendarScreen(emptyList(), false, {}, {}, {}, {}, {})
    }
}

@Preview(name = "План приготовления", widthDp = 390, showBackground = true)
@Composable
private fun PlanPreview() {
    FreshCookTheme(darkTheme = false) {
        MealPlanScreen(emptyList(), false, {}, {}, {}, {}, {}, {}, {}, {})
    }
}
