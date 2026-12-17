package com.example.freshcook.presentation.recipes

/** Editable ingredient row data used by the personal recipe form. */
internal data class IngredientField(
    val name: String = "",
    val quantity: String = "1",
    val unit: String = "шт.",
)
