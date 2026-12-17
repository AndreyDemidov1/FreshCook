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
import com.example.freshcook.R
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

/** Отмеченное, неотмеченное и отключённое состояние строк выбора. */
@Composable
private fun SelectionRowSamples() {
    var products by remember { mutableStateOf(true) }
    var recipes by remember { mutableStateOf(false) }
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FreshCookSelectionRow(
                label = "Продукты и сроки",
                iconRes = R.drawable.ic_fridge,
                checked = products,
                onCheckedChange = { products = it },
            )
            FreshCookSelectionRow(
                label = "Собственные рецепты",
                iconRes = R.drawable.ic_recipe,
                checked = recipes,
                onCheckedChange = { recipes = it },
            )
            FreshCookSelectionRow(
                label = "Настройки (недоступно)",
                iconRes = R.drawable.ic_bell,
                checked = false,
                onCheckedChange = {},
                enabled = false,
            )
        }
    }
}

@Preview(name = "Selection rows – Light", showBackground = true, widthDp = 390)
@Composable
private fun SelectionRowsLightPreview() {
    FreshCookTheme(darkTheme = false) { SelectionRowSamples() }
}

@Preview(name = "Selection rows – Dark", showBackground = true, widthDp = 390)
@Composable
private fun SelectionRowsDarkPreview() {
    FreshCookTheme(darkTheme = true) { SelectionRowSamples() }
}
