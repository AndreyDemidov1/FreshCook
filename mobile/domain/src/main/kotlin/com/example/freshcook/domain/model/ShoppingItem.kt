package com.example.freshcook.domain.model

import java.math.BigDecimal

/** Distinguishes manually entered and generated shopping items. */
enum class ShoppingSource { MANUAL, GENERATED }

/** Shopping-list entry containing quantity, unit, source and checked state. */
data class ShoppingItem(
    val id: String,
    val name: String,
    val quantity: BigDecimal,
    val unit: MeasurementUnit,
    val source: ShoppingSource,
    val checked: Boolean = false,
    val productId: String? = null,
)

/** Ingredient quantity still needed after accounting for usable stock. */
data class MissingIngredient(
    val name: String,
    val quantity: BigDecimal,
    val unit: MeasurementUnit,
    val productId: String? = null,
)

/** Calculated collection of missing ingredient quantities. */
data class MissingIngredientsReport(
    val missing: List<MissingIngredient>,
)

/** Recipe paired with information used to evaluate its suitability for available stock. */
data class RecipeRecommendation(
    val recipe: Recipe,
    val missing: List<MissingIngredient>,
    /** Минимальное число дней до истечения пригодного ингредиента, если он имеется. */
    val nearestExpiryDays: Long?,
)

/** Collection of recipe recommendations returned by the recommendation scenario. */
data class RecipeRecommendations(
    val canCook: List<RecipeRecommendation>,
    val needToBuy: List<RecipeRecommendation>,
)
