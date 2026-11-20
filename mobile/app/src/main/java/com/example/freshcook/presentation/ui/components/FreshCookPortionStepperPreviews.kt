package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Composable
private fun PortionSample() {
    var portions by remember { mutableIntStateOf(2) }
    Surface(color = MaterialTheme.colorScheme.background) {
        FreshCookPortionStepper(portions = portions, onPortionsChange = { portions = it }, modifier = Modifier.padding(22.dp))
    }
}

@Preview(name = "Portions – Light", widthDp = 390, showBackground = true)
@Composable
private fun PortionsLightPreview() {
    FreshCookTheme(darkTheme = false) { PortionSample() }
}

@Preview(name = "Portions – Dark", widthDp = 390, showBackground = true)
@Composable
private fun PortionsDarkPreview() {
    FreshCookTheme(darkTheme = true) { PortionSample() }
}

/** Проверка: при 9 → 10 порциях минус и плюс остаются на месте. */
@Composable
private fun PortionWidthSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FreshCookPortionStepper(portions = 9, onPortionsChange = {})
            FreshCookPortionStepper(portions = 10, onPortionsChange = {})
            FreshCookPortionStepper(portions = 99, onPortionsChange = {})
        }
    }
}

@Preview(name = "Portions 9/10/99 – Light", widthDp = 390, showBackground = true)
@Composable
private fun PortionsWidthLightPreview() {
    FreshCookTheme(darkTheme = false) { PortionWidthSamples() }
}

@Preview(name = "Portions 9/10/99 – Dark", widthDp = 390, showBackground = true)
@Composable
private fun PortionsWidthDarkPreview() {
    FreshCookTheme(darkTheme = true) { PortionWidthSamples() }
}
