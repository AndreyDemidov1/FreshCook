package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Composable
private fun RecipeCardSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FreshCookRecipeCard(
                name = "Паста с грибами",
                cookingMinutes = 25,
                servings = 2,
                availableIngredients = 5,
                totalIngredients = 6,
                imageRes = R.drawable.img_pasta_mushrooms,
            )
            FreshCookRecipeCard(
                name = "Овощной омлет",
                cookingMinutes = 15,
                servings = 1,
                availableIngredients = 4,
                totalIngredients = 4,
            )
            FreshCookRecipeCard(
                name = "Загрузка рецепта",
                cookingMinutes = 0,
                servings = 0,
                availableIngredients = 0,
                totalIngredients = 0,
                isLoading = true,
            )
        }
    }
}

@Preview(name = "Recipe cards – Light", widthDp = 390, showBackground = true)
@Composable
private fun RecipeCardsLightPreview() {
    FreshCookTheme(darkTheme = false) { RecipeCardSamples() }
}

@Preview(name = "Recipe cards – Dark", widthDp = 390, showBackground = true)
@Composable
private fun RecipeCardsDarkPreview() {
    FreshCookTheme(darkTheme = true) { RecipeCardSamples() }
}
