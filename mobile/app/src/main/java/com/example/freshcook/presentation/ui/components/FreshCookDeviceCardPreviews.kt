package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

/** Карточки сеансов из раздела безопасности. */
@Composable
private fun DeviceCardSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FreshCookDeviceCard(
                deviceName = "Текущее устройство",
                sessionDescription = "Android · активный сеанс",
            )
            FreshCookDeviceCard(
                deviceName = "Дополнительное устройство",
                sessionDescription = "Android · другой сеанс",
            )
        }
    }
}

@Preview(name = "Device cards – Light", showBackground = true, widthDp = 390)
@Composable
private fun DeviceCardsLightPreview() {
    FreshCookTheme(darkTheme = false) { DeviceCardSamples() }
}

@Preview(name = "Device cards – Dark", showBackground = true, widthDp = 390)
@Composable
private fun DeviceCardsDarkPreview() {
    FreshCookTheme(darkTheme = true) { DeviceCardSamples() }
}
