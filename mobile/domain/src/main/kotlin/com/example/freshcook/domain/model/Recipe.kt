package com.example.freshcook.domain.model

import java.math.BigDecimal

/** Ingredient definition with quantity, measurement unit and optional product reference. */
data class RecipeIngredient(
    val name: String,
    val quantity: BigDecimal?,
    val unit: MeasurementUnit,
    val productId: String? = null,
    /** Исходная мера провайдера; до подтверждения неоднозначные меры не пересчитываются. */
    val originalMeasureText: String? = null,
)

/** Domain recipe containing ingredients, preparation steps and base servings. */
data class Recipe(
    val id: String,
    val title: String,
    val baseServings: Int,
    val ingredients: List<RecipeIngredient>,
    val steps: List<String>,
    val imageUrl: String? = null,
)

/** Selected recipe identifier and requested number of portions. */
data class MealPlanSelection(
    val recipeId: String,
    val portions: Int,
)
