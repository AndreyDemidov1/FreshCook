package com.example.freshcook.presentation.navigation

import kotlinx.serialization.Serializable

/** Типизированные маршруты: передаём ID рецепта, а не весь объект. */
@Serializable
data object ProductsRoute

@Serializable
data object AllProductsRoute

@Serializable
data object RecipesRoute

@Serializable
data class RecipeDetailsRoute(
    val recipeId: String,
)

@Serializable
data object ShoppingRoute
