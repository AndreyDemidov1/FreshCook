package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Composable
private fun ButtonPreviewContent() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val buttonModifier = Modifier.width(220.dp)

            FreshCookButton(
                text = "Добавить продукт",
                onClick = {},
                modifier = buttonModifier,
            )

            FreshCookButton(
                text = "Изменить",
                onClick = {},
                modifier = buttonModifier,
                style = FreshCookButtonStyle.SECONDARY,
            )

            FreshCookButton(
                text = "Сохранение",
                onClick = {},
                isLoading = true,
                modifier = buttonModifier,
            )

            FreshCookButton(
                text = "Недоступно",
                onClick = {},
                enabled = false,
                modifier = buttonModifier,
            )
        }
    }
}

@Preview(name = "Buttons – Light", showBackground = true)
@Composable
private fun ButtonsLightPreview() {
    FreshCookTheme(darkTheme = false) { ButtonPreviewContent() }
}

@Preview(name = "Buttons – Dark", showBackground = true)
@Composable
private fun ButtonsDarkPreview() {
    FreshCookTheme(darkTheme = true) { ButtonPreviewContent() }
}

