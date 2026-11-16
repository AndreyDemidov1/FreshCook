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
private fun TextFieldSamples() {
    var product by remember { mutableStateOf("Молоко") }
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.width(330.dp).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FreshCookTextField(
                value = product,
                onValueChange = { product = it },
                label = "Название продукта",
                placeholder = "Введите название",
            )
            FreshCookTextField(
                value = "",
                onValueChange = {},
                label = "Название продукта",
                placeholder = "Например, молоко",
                error = "Укажите название",
            )
            FreshCookTextField(
                value = "Недоступное поле",
                onValueChange = {},
                label = "Поле только для просмотра",
                enabled = false,
            )
        }
    }
}

@Preview(name = "Text fields – Light", showBackground = true)
@Composable
private fun TextFieldsLightPreview() {
    FreshCookTheme(darkTheme = false) { TextFieldSamples() }
}

@Preview(name = "Text fields – Dark", showBackground = true)
@Composable
private fun TextFieldsDarkPreview() {
    FreshCookTheme(darkTheme = true) { TextFieldSamples() }
}
