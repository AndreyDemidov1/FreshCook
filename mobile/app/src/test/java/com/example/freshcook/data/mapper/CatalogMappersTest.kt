package com.example.freshcook.data.mapper

import com.example.freshcook.data.remote.dto.ProductLookupDto
import com.example.freshcook.data.remote.dto.RecipeDetailDto
import com.example.freshcook.data.remote.dto.RecipeIngredientDto
import com.example.freshcook.data.remote.dto.RecipeSummaryDto
import com.example.freshcook.domain.model.MeasurementUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

/** Regression tests for catalog mappers. */
class CatalogMappersTest {
    /** Test case: product maps without inventing our category id. */
    @Test fun productMapsWithoutInventingOurCategoryId() {
        val mapped =
            ProductLookupDto(
                barcode = "3017620422003",
                name = "  Паста  ",
                categories = listOf("en:pasta"),
                imageUrl = "https://example.org/pasta.jpg",
            ).toDomain("local-1")
        assertEquals("local-1", mapped.id)
        assertEquals("Паста", mapped.name)
        assertEquals("3017620422003", mapped.gtin)
        assertNull(mapped.categoryId)
        assertEquals("https://example.org/pasta.jpg", mapped.imageUrl)
    }

    /** Test case: product without name uses explicit fallback and rejects insecure image. */
    @Test fun productWithoutNameUsesExplicitFallbackAndRejectsInsecureImage() {
        val mapped = ProductLookupDto(barcode = "12345678", imageUrl = "http://example.org/x.png").toDomain("id")
        assertEquals("Товар 12345678", mapped.name)
        assertNull(mapped.imageUrl)
    }

    /** Test case: product without valid barcode is not silently accepted. */
    @Test(expected = IllegalArgumentException::class)
    fun productWithoutValidBarcodeIsNotSilentlyAccepted() {
        ProductLookupDto(barcode = "bad").toDomain("id")
    }

    /** Test case: recipe preview does not pretend to contain ingredients. */
    @Test fun recipePreviewDoesNotPretendToContainIngredients() {
        val summary = RecipeSummaryDto(id = "52772", name = " Chicken ").toDomain()
        assertEquals("52772", summary.id)
        assertEquals("Chicken", summary.title)
    }

    /** Test case: known recipe units map to domain with quantities. */
    @Test fun knownRecipeUnitsMapToDomainWithQuantities() {
        val entry = RecipeIngredientDto("Flour", "250 g", 250.0, "g").toDomain()
        assertEquals("Flour", entry.name)
        assertEquals(MeasurementUnit.GRAM, entry.unit)
        assertEquals(0, BigDecimal("250").compareTo(requireNotNull(entry.quantity)))
        assertEquals("250 g", entry.originalMeasureText)
    }

    /** Test case: known metric measure text is recovered when server omits numeric fields. */
    @Test fun knownMetricMeasureTextIsRecoveredWhenServerOmitsNumericFields() {
        val entry = RecipeIngredientDto("mozzarella balls", "200 g", null, null).toDomain()
        assertEquals(MeasurementUnit.GRAM, entry.unit)
        assertEquals(0, BigDecimal("200").compareTo(requireNotNull(entry.quantity)))
    }

    /** Test case: bunch is still unresolved and never pretends to be pieces. */
    @Test fun bunchIsStillUnresolvedAndNeverPretendsToBePieces() {
        val entry = RecipeIngredientDto("fresh basil", "1 bunch", null, null).toDomain()
        assertEquals(MeasurementUnit.UNKNOWN, entry.unit)
        assertNull(entry.quantity)
    }

    /** Test case: unknown unit is preserved but not converted into fake quantity. */
    @Test fun unknownUnitIsPreservedButNotConvertedIntoFakeQuantity() {
        val entry = RecipeIngredientDto("Milk", "one glass", null, null).toDomain()
        assertNull(entry.quantity)
        assertEquals(MeasurementUnit.UNKNOWN, entry.unit)
        assertEquals("one glass", entry.originalMeasureText)
    }

    /** Test case: unknown unit with number does not make unsupported conversion. */
    @Test fun unknownUnitWithNumberDoesNotMakeUnsupportedConversion() {
        val entry = RecipeIngredientDto("Milk", "1 cup", 1.0, "cup").toDomain()
        assertNull(entry.quantity)
        assertEquals(MeasurementUnit.UNKNOWN, entry.unit)
    }

    /** Test case: recipe detail maps ingredients and instructions. */
    @Test fun recipeDetailMapsIngredientsAndInstructions() {
        val mapped =
            RecipeDetailDto(
                id = "52772",
                name = "Rice",
                instructions = "Cook the rice.",
                ingredients = listOf(RecipeIngredientDto("Rice", "1 cup")),
            ).toDomain()
        assertEquals("Rice", mapped.title)
        assertEquals(listOf("Cook the rice."), mapped.steps)
        assertEquals(1, mapped.ingredients.size)
        assertNull(mapped.ingredients.first().quantity)
    }
}
