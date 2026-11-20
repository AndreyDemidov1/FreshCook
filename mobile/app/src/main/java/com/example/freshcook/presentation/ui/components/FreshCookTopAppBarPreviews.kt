package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Composable
private fun TopBarSamples(initialDarkTheme: Boolean) {
    var darkTheme by remember { mutableStateOf(initialDarkTheme) }
    FreshCookTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column {
                FreshCookTopAppBar(
                    title = "Мои продукты",
                    subtitle = "Все запасы под рукой",
                    darkTheme = darkTheme,
                    onThemeChange = { darkTheme = it },
                    onProfileClick = {},
                )
                FreshCookTopAppBar(
                    title = "Добавить продукт",
                    subtitle = "Вручную или по штрихкоду/QR-коду",
                    darkTheme = darkTheme,
                    onThemeChange = { darkTheme = it },
                    onBackClick = {},
                    onProfileClick = {},
                )
            }
        }
    }
}

@Preview(name = "Top app bar – Light", widthDp = 390, showBackground = true)
@Composable
private fun TopBarLightPreview() {
    TopBarSamples(initialDarkTheme = false)
}

@Preview(name = "Top app bar – Dark", widthDp = 390, showBackground = true)
@Composable
private fun TopBarDarkPreview() {
    TopBarSamples(initialDarkTheme = true)
}
