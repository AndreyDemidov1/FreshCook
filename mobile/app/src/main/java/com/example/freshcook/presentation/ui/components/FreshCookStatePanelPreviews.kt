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
private fun ScreenStateSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FreshCookStatePanel(FreshCookScreenState.EMPTY)
            FreshCookStatePanel(FreshCookScreenState.OFFLINE)
            FreshCookStatePanel(FreshCookScreenState.ERROR)
        }
    }
}

@Preview(name = "States – Light", widthDp = 390, showBackground = true)
@Composable
private fun StatesLightPreview() {
    FreshCookTheme(darkTheme = false) { ScreenStateSamples() }
}

@Preview(name = "States – Dark", widthDp = 390, showBackground = true)
@Composable
private fun StatesDarkPreview() {
    FreshCookTheme(darkTheme = true) { ScreenStateSamples() }
}
