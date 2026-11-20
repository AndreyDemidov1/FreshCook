package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Composable
private fun ProfileMenuSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FreshCookProfileMenuRow("Редактировать профиль", "Имя и электронная почта", R.drawable.ic_pencil, onClick = {})
            FreshCookProfileMenuRow(
                "Мои рецепты",
                "Созданные и сохранённые блюда",
                R.drawable.ic_recipe,
                onClick = {},
                iconTint = MaterialTheme.colorScheme.secondary,
            )
            FreshCookProfileMenuRow("Синхронизация", "Резервное копирование", R.drawable.ic_sync, onClick = {})
            FreshCookProfileMenuRow("Безопасность", "Пароль и устройства", R.drawable.ic_lock, onClick = {})
        }
    }
}

@Preview(name = "Profile menu – Light", widthDp = 390, showBackground = true)
@Composable
private fun ProfileMenuLightPreview() {
    FreshCookTheme(darkTheme = false) { ProfileMenuSamples() }
}

@Preview(name = "Profile menu – Dark", widthDp = 390, showBackground = true)
@Composable
private fun ProfileMenuDarkPreview() {
    FreshCookTheme(darkTheme = true) { ProfileMenuSamples() }
}

@Preview(name = "Profile menu – Light · narrow", widthDp = 320, showBackground = true)
@Composable
private fun ProfileMenuNarrowLightPreview() {
    FreshCookTheme(darkTheme = false) { ProfileMenuSamples() }
}

@Preview(name = "Profile menu – Dark · narrow", widthDp = 320, showBackground = true)
@Composable
private fun ProfileMenuNarrowDarkPreview() {
    FreshCookTheme(darkTheme = true) { ProfileMenuSamples() }
}
