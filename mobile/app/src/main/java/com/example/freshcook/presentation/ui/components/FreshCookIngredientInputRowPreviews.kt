package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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

/** Редактируемые поля ингредиента и состояние только для просмотра. */
@Composable
private fun IngredientInputSamples() {
    var name by remember { mutableStateOf("Макароны") }
    var quantity by remember { mutableStateOf("200") }
    var unit by remember { mutableStateOf("г") }
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FreshCookIngredientInputRow(
                name = name,
                onNameChange = { name = it },
                quantity = quantity,
                onQuantityChange = { quantity = it },
                unit = unit,
                onUnitChange = { unit = it },
            )
            FreshCookIngredientInputRow(
                name = "",
                onNameChange = {},
                quantity = "",
                onQuantityChange = {},
                unit = "шт.",
                onUnitChange = {},
                quantityError = "Укажите количество",
            )
            FreshCookIngredientInputRow(
                name = "Молоко",
                onNameChange = {},
                quantity = "250",
                onQuantityChange = {},
                unit = "мл",
                onUnitChange = {},
                enabled = false,
            )
        }
    }
}

@Preview(name = "Ingredient inputs – Light", showBackground = true, widthDp = 390)
@Composable
private fun IngredientInputsLightPreview() {
    FreshCookTheme(darkTheme = false) { IngredientInputSamples() }
}

@Preview(name = "Ingredient inputs – Dark", showBackground = true, widthDp = 390)
@Composable
private fun IngredientInputsDarkPreview() {
    FreshCookTheme(darkTheme = true) { IngredientInputSamples() }
}
