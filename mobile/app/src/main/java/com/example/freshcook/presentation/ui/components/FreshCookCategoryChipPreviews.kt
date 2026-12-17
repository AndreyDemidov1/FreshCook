package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
private fun CategoryChipSamples() {
    var selected by remember { mutableStateOf("Овощи") }
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Овощи", "Молочные").forEach { category ->
                    FreshCookCategoryChip(
                        label = category,
                        selected = selected == category,
                        onClick = { selected = category },
                    )
                }
            }
            FreshCookCategoryChip(
                label = "Недоступно",
                selected = false,
                onClick = {},
                enabled = false,
            )
        }
    }
}

@Preview(name = "Category chips – Light", showBackground = true)
@Composable
private fun CategoryChipsLightPreview() {
    FreshCookTheme(darkTheme = false) { CategoryChipSamples() }
}

@Preview(name = "Category chips – Dark", showBackground = true)
@Composable
private fun CategoryChipsDarkPreview() {
    FreshCookTheme(darkTheme = true) { CategoryChipSamples() }
}
