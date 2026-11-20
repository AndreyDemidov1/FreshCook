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

/** Личная коллекция: рецепт с фотографией и без неё. */
@Composable
private fun PersonalRecipeSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FreshCookPersonalRecipeRow(
                name = "Паста с грибами",
                description = "В избранном · 25 минут",
                imageRes = R.drawable.img_pasta_mushrooms,
                onClick = {},
            )
            FreshCookPersonalRecipeRow(
                name = "Мой рецепт",
                description = "Свой рецепт · 15 минут",
                onClick = {},
            )
        }
    }
}

@Preview(name = "Personal recipes – Light", showBackground = true, widthDp = 390)
@Composable
private fun PersonalRecipesLightPreview() {
    FreshCookTheme(darkTheme = false) { PersonalRecipeSamples() }
}

@Preview(name = "Personal recipes – Dark", showBackground = true, widthDp = 390)
@Composable
private fun PersonalRecipesDarkPreview() {
    FreshCookTheme(darkTheme = true) { PersonalRecipeSamples() }
}
