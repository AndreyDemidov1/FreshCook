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
private fun StatusBadgeSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FreshnessStatus.entries.forEach { status ->
                FreshCookStatusBadge(status = status)
            }
        }
    }
}

@Preview(name = "Status badges – Light", showBackground = true)
@Composable
private fun StatusBadgesLightPreview() {
    FreshCookTheme(darkTheme = false) { StatusBadgeSamples() }
}

@Preview(name = "Status badges – Dark", showBackground = true)
@Composable
private fun StatusBadgesDarkPreview() {
    FreshCookTheme(darkTheme = true) { StatusBadgeSamples() }
}
