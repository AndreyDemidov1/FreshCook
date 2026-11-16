package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
private fun ProductQuantitySamples() {
    var quantity by remember { mutableStateOf("200") }
    var unit by remember { mutableStateOf("г") }
    var emptyQuantity by remember { mutableStateOf("") }
    var emptyUnit by remember { mutableStateOf("л") }
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            FreshCookQuantityUnitRow(
                quantity = quantity,
                onQuantityChange = { quantity = it },
                unit = unit,
                onUnitChange = { unit = it },
            )
            FreshCookQuantityUnitRow(
                quantity = emptyQuantity,
                onQuantityChange = { emptyQuantity = it },
                unit = emptyUnit,
                onUnitChange = { emptyUnit = it },
                quantityError = if (emptyQuantity.isBlank()) "Укажите количество" else null,
            )
            FreshCookQuantityUnitRow(
                quantity = "2",
                onQuantityChange = {},
                unit = "шт.",
                onUnitChange = {},
                enabled = false,
            )
        }
    }
}

@Preview(name = "Product quantity + unit – Light", showBackground = true, widthDp = 390)
@Composable
private fun ProductQuantityLightPreview() {
    FreshCookTheme(darkTheme = false) { ProductQuantitySamples() }
}

@Preview(name = "Product quantity + unit – Dark", showBackground = true, widthDp = 390)
@Composable
private fun ProductQuantityDarkPreview() {
    FreshCookTheme(darkTheme = true) { ProductQuantitySamples() }
}
