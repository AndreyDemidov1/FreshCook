package com.example.freshcook.domain.model

import java.math.BigDecimal

data class RecipeIngredient(
    val name: String,
    val quantity: BigDecimal?,
    val unit: MeasurementUnit,
    val productId: String? = null,
)

data class Recipe(
    val id: String,
    val title: String,
    val baseServings: Int,
    val ingredients: List<RecipeIngredient>,
    val steps: List<String>,
    val imageUrl: String? = null,
)

data class MealPlanSelection(
    val recipeId: String,
    val portions: Int,
)
