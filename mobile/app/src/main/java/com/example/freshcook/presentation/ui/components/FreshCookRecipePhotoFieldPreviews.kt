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

/** Поле фотографии при добавлении рецепта: заполненное, пустое, недоступное. */
@Composable
private fun RecipePhotoSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FreshCookRecipePhotoField(
                caption = "Простой домашний ужин",
                imageRes = R.drawable.img_pasta_mushrooms,
                onClick = {},
            )
            FreshCookRecipePhotoField(caption = "Добавить фотографию", onClick = {})
            FreshCookRecipePhotoField(
                caption = "Выбор фотографии недоступен",
                onClick = {},
                enabled = false,
            )
        }
    }
}

@Preview(name = "Recipe photos – Light", showBackground = true, widthDp = 390)
@Composable
private fun RecipePhotosLightPreview() {
    FreshCookTheme(darkTheme = false) { RecipePhotoSamples() }
}

@Preview(name = "Recipe photos – Dark", showBackground = true, widthDp = 390)
@Composable
private fun RecipePhotosDarkPreview() {
    FreshCookTheme(darkTheme = true) { RecipePhotoSamples() }
}
