package com.example.freshcook.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Preview(name = "Light Theme", showBackground = true)
@Composable
private fun HomeScreenLightPreview() {
    FreshCookTheme(darkTheme = false) {
        HomeScreen(title = "FreshCook")
    }
}

@Preview(name = "Dark Theme", showBackground = true)
@Composable
private fun HomeScreenDarkPreview() {
    FreshCookTheme(darkTheme = true) {
        HomeScreen(title = "FreshCook")
    }
}
