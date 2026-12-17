package com.example.freshcook.data.local

import com.example.freshcook.data.local.mapper.toDomain
import com.example.freshcook.data.local.mapper.toEntity
import com.example.freshcook.data.local.mapper.toSearchCache
import com.example.freshcook.data.local.mapper.toSummaries
import com.example.freshcook.domain.model.CatalogRecipeSummary
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.model.RecipeIngredient
import com.example.freshcook.domain.model.ShoppingItem
import com.example.freshcook.domain.model.ShoppingSource
import com.example.freshcook.domain.model.StockBatch
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

/** Regression tests for local mappers. */
class LocalMappersTest {
    private val json = Json

    /** Test case: product round trip preserves all fields. */
    @Test fun productRoundTripPreservesAllFields() {
        val input = Product("p1", "Молоко", "dairy", "12345678", "https://image.test/a", "content://photo")
        assertEquals(input, input.toEntity().toDomain())
    }

    /** Test case: stock round trip preserves precision and unknown expiry. */
    @Test fun stockRoundTripPreservesPrecisionAndUnknownExpiry() {
        val input =
            StockBatch(
                "b1",
                "p1",
                BigDecimal("0.000123456789"),
                MeasurementUnit.KILOGRAM,
                null,
                "fridge",
                true,
                "drawer",
            )
        val actual = input.toEntity().toDomain()
        assertEquals(input, actual)
        assertEquals("0.000123456789", input.toEntity().quantity)
        assertNull(actual.expiryDate)
    }

    /** Test case: stock round trip preserves expiry date. */
    @Test fun stockRoundTripPreservesExpiryDate() {
        val input = StockBatch("b2", "p2", BigDecimal("2.5"), MeasurementUnit.LITER, LocalDate.of(2027, 1, 4), "f")
        assertEquals(input, input.toEntity().toDomain())
    }

    /** Test case: recipe cache does not invent quantities. */
    @Test fun recipeCacheDoesNotInventQuantities() {
        val input =
            Recipe(
                "52772",
                "Рис",
                1,
                listOf(RecipeIngredient("Мука", null, MeasurementUnit.UNKNOWN, originalMeasureText = "one cup")),
                listOf("Step one", "Step two"),
            )
        assertEquals(input, input.toEntity(json).toDomain(json))
    }

    /** Test case: recipe cache keeps big decimals exactly. */
    @Test fun recipeCacheKeepsBigDecimalsExactly() {
        val input =
            Recipe(
                "42",
                "Рецепт",
                2,
                listOf(RecipeIngredient("Salt", BigDecimal("0.025"), MeasurementUnit.GRAM)),
                emptyList(),
            )
        assertEquals(input, input.toEntity(json).toDomain(json))
    }

    /** Test case: search cache round trip preserves order. */
    @Test fun searchCacheRoundTripPreservesOrder() {
        val input =
            listOf(
                CatalogRecipeSummary("1", "Суп"),
                CatalogRecipeSummary("2", "Салат", "https://example.test/2.png"),
            )
        val cache = input.toSearchCache("суп", 100L, json)
        assertEquals(100L, cache.updatedAtEpochMillis)
        assertEquals(input, cache.toSummaries(json))
    }

    /** Meal plan persistence preserves the requested portions. */
    @Test
    fun mealPlanRoundTripPreservesPortions() {
        val input = MealPlanSelection("personal:1", 12)
        assertEquals(input, input.toEntity().toDomain())
    }

    /** Shopping persistence preserves exact quantity, source and checked state. */
    @Test
    fun shoppingRoundTripPreservesState() {
        val input = ShoppingItem("item", "Milk", BigDecimal("0.125"), MeasurementUnit.LITER, ShoppingSource.MANUAL, true, "p1")
        assertEquals(input, input.toEntity().toDomain())
    }
}
