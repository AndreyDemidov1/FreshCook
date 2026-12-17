package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

/** Кнопки-строки из профиля и редактора рецептов. */
@Composable
private fun ActionRowSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FreshCookActionRow(
                text = "Изменить фото профиля",
                iconRes = R.drawable.ic_user_big,
                onClick = {},
                style = FreshCookActionRowStyle.FILLED,
            )
            FreshCookActionRow(
                text = "Добавить ингредиент",
                iconRes = R.drawable.ic_plus,
                onClick = {},
            )
            FreshCookActionRow(
                text = "Добавить ингредиент",
                iconRes = R.drawable.ic_plus,
                onClick = {},
                enabled = false,
            )
        }
    }
}

@Preview(name = "Action rows – Light", showBackground = true, widthDp = 390)
@Composable
private fun ActionRowsLightPreview() {
    FreshCookTheme(darkTheme = false) { ActionRowSamples() }
}

@Preview(name = "Action rows – Dark", showBackground = true, widthDp = 390)
@Composable
private fun ActionRowsDarkPreview() {
    FreshCookTheme(darkTheme = true) { ActionRowSamples() }
}
