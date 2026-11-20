package com.example.freshcook.domain.model

import java.math.BigDecimal

enum class ShoppingSource { MANUAL, GENERATED }

data class ShoppingItem(
    val id: String,
    val name: String,
    val quantity: BigDecimal,
    val unit: MeasurementUnit,
    val source: ShoppingSource,
    val checked: Boolean = false,
    val productId: String? = null,
)

data class MissingIngredient(
    val name: String,
    val quantity: BigDecimal,
    val unit: MeasurementUnit,
    val productId: String? = null,
)

data class MissingIngredientsReport(
    val missing: List<MissingIngredient>,
)

data class RecipeRecommendation(
    val recipe: Recipe,
    val missing: List<MissingIngredient>,
    /** Минимальное число дней до истечения пригодного ингредиента, если он имеется. */
    val nearestExpiryDays: Long?,
)

data class RecipeRecommendations(
    val canCook: List<RecipeRecommendation>,
    val needToBuy: List<RecipeRecommendation>,
)
