package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Composable
private fun ThemeToggleSamples(startInDarkTheme: Boolean) {
    var darkTheme by remember { mutableStateOf(startInDarkTheme) }
    FreshCookTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FreshCookThemeToggle(
                    darkTheme = darkTheme,
                    onDarkThemeChange = { darkTheme = it },
                )
                Text(
                    text = if (darkTheme) "Тёмная тема" else "Светлая тема",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
    }
}

@Preview(
    name = "Theme toggle – Light",
    showBackground = true,
    widthDp = 220,
)
@Composable
private fun ThemeToggleLightPreview() {
    ThemeToggleSamples(startInDarkTheme = false)
}

@Preview(
    name = "Theme toggle – Dark",
    showBackground = true,
    widthDp = 220,
)
@Composable
private fun ThemeToggleDarkPreview() {
    ThemeToggleSamples(startInDarkTheme = true)
}
