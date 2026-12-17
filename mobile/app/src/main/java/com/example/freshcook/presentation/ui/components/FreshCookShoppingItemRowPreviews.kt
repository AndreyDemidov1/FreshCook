package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
private fun ShoppingRowSamples() {
    var milkChecked by remember { mutableStateOf(false) }
    var tomatoesChecked by remember { mutableStateOf(true) }
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.width(360.dp).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FreshCookShoppingItemRow(
                name = "Молоко",
                quantityText = "2 л",
                checked = milkChecked,
                isManual = true,
                onCheckedChange = { milkChecked = it },
            )
            FreshCookShoppingItemRow(
                name = "Помидоры",
                quantityText = "500 г",
                checked = tomatoesChecked,
                isManual = false,
                onCheckedChange = { tomatoesChecked = it },
            )
        }
    }
}

@Preview(name = "Shopping rows – Light", showBackground = true)
@Composable
private fun ShoppingRowsLightPreview() {
    FreshCookTheme(darkTheme = false) { ShoppingRowSamples() }
}

@Preview(name = "Shopping rows – Dark", showBackground = true)
@Composable
private fun ShoppingRowsDarkPreview() {
    FreshCookTheme(darkTheme = true) { ShoppingRowSamples() }
}
