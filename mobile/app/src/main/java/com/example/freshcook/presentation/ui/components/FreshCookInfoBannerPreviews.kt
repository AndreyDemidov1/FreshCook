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
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Composable
private fun BannerSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FreshCookInfoBanner("3 продукта требуют внимания", "Пора выбрать, что приготовить")
            FreshCookInfoBanner("Копия данных", "Последняя синхронизация: не выполнена", style = FreshCookBannerStyle.INFO)
        }
    }
}

@Preview(name = "Banners – Light", widthDp = 390, showBackground = true)
@Composable
private fun BannersLightPreview() {
    FreshCookTheme(darkTheme = false) { BannerSamples() }
}

@Preview(name = "Banners – Dark", widthDp = 390, showBackground = true)
@Composable
private fun BannersDarkPreview() {
    FreshCookTheme(darkTheme = true) { BannerSamples() }
}
