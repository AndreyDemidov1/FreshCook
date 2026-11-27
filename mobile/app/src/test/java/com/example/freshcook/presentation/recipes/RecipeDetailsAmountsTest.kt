package com.example.freshcook.presentation.recipes

import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.RecipeIngredient
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class RecipeDetailsAmountsTest {
    @Test
    fun scalesKnownQuantitiesToSelectedPortions() {
        val ingredient = RecipeIngredient("Молоко", BigDecimal("250"), MeasurementUnit.MILLILITER)
        assertEquals("500 мл", ingredientAmount(ingredient, portions = 4, baseServings = 2))
    }

    @Test
    fun preservesUnresolvedMeasuresInsteadOfInventingConversion() {
        val ingredient =
            RecipeIngredient(
                name = "Соль",
                quantity = null,
                unit = MeasurementUnit.UNKNOWN,
                originalMeasureText = "щепотка",
            )
        assertEquals("щепотка", ingredientAmount(ingredient, portions = 4, baseServings = 2))
    }

    @Test
    fun doesNotDivideByZeroForInvalidImportedRecipe() {
        val ingredient = RecipeIngredient("Мука", BigDecimal("200"), MeasurementUnit.GRAM)
        assertEquals("Количество нужно уточнить", ingredientAmount(ingredient, portions = 2, baseServings = 0))
    }
}
