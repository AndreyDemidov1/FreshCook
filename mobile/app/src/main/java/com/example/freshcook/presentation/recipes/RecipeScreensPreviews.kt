package com.example.freshcook.presentation.recipes

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.model.RecipeIngredient
import com.example.freshcook.presentation.ui.theme.FreshCookTheme
import java.math.BigDecimal

@Preview(name = "Рецепты – светлая", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun RecipesLightPreview() {
    FreshCookTheme(darkTheme = false) {
        RecipesScreen(
            state =
                RecipesUiState(
                    loadingSaved = false,
                    saved =
                        listOf(
                            Recipe("omelette", "Овощной омлет", 2, emptyList(), emptyList()),
                            Recipe("pasta", "Паста с грибами", 2, emptyList(), emptyList()),
                        ),
                ),
            darkTheme = false,
            onThemeChange = {},
            onProfileClick = {},
            onTabSelected = {},
            onQueryChange = {},
            onSearch = {},
            onOpenRecipe = {},
        )
    }
}

@Preview(name = "Детали рецепта – светлая", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun RecipeDetailsLightPreview() {
    val recipe =
        Recipe(
            "omelette",
            "Овощной омлет",
            2,
            listOf(RecipeIngredient("Молоко", BigDecimal("100"), MeasurementUnit.MILLILITER)),
            listOf("Смешай ингредиенты", "Готовь на сковороде"),
        )
    FreshCookTheme(darkTheme = false) {
        RecipeDetailsScreen(
            state = RecipeDetailsUiState.Content(recipe, portions = 2),
            darkTheme = false,
            onThemeChange = {},
            onProfileClick = {},
            onBack = {},
            onTabSelected = {},
            onPortionsChange = {},
            onAddToPlan = {},
            onRetry = {},
        )
    }
}
