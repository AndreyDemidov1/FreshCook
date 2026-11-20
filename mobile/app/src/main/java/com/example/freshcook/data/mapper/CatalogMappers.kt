package com.example.freshcook.data.mapper

import com.example.freshcook.data.remote.dto.ProductLookupDto
import com.example.freshcook.data.remote.dto.RecipeDetailDto
import com.example.freshcook.data.remote.dto.RecipeIngredientDto
import com.example.freshcook.data.remote.dto.RecipeSummaryDto
import com.example.freshcook.domain.model.CatalogRecipeSummary
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.model.RecipeIngredient
import java.math.BigDecimal

/** id генерируется на уровне источника/хранилища, а не случайным образом внутри маппера. */
fun ProductLookupDto.toDomain(localId: String): Product {
    require(localId.isNotBlank()) { "Empty local product id" }
    require(barcode.matches(Regex("[0-9]{8,14}"))) { "Invalid GTIN" }
    val title = name?.trim().orEmpty().ifEmpty { "Товар $barcode" }
    return Product(
        id = localId,
        name = title,
        categoryId = null, // Категории Open Food Facts не являются ID категорий нашей БД.
        gtin = barcode,
        imageUrl = imageUrl?.takeIf { it.startsWith("https://") },
    )
}

fun RecipeSummaryDto.toDomain(): CatalogRecipeSummary {
    require(id.isNotBlank() && name.isNotBlank()) { "Recipe summary without id/name" }
    return CatalogRecipeSummary(id, name.trim(), imageUrl?.takeIf { it.startsWith("https://") })
}

/** Неразрешённые меры не преобразуются в граммы/штуки по догадке. */
fun RecipeIngredientDto.toDomain(): RecipeIngredient {
    require(name.isNotBlank()) { "Ingredient without name" }
    val knownUnit =
        when (unit?.trim()?.lowercase()) {
            "g", "gram", "grams", "г" -> MeasurementUnit.GRAM
            "kg", "kilogram", "kilograms", "кг" -> MeasurementUnit.KILOGRAM
            "ml", "milliliter", "milliliters", "мл" -> MeasurementUnit.MILLILITER
            "l", "liter", "liters", "л" -> MeasurementUnit.LITER
            "piece", "pieces", "pcs", "шт", "шт." -> MeasurementUnit.PIECE
            else -> MeasurementUnit.UNKNOWN
        }
    // Если единица неизвестна, количество намеренно не используется в расчётах.
    val safeQuantity =
        if (knownUnit != MeasurementUnit.UNKNOWN && quantity != null && quantity > 0) {
            BigDecimal(quantity.toString())
        } else {
            null
        }
    return RecipeIngredient(
        name = name.trim(),
        quantity = safeQuantity,
        unit = knownUnit,
        originalMeasureText = measureText.ifBlank { null },
    )
}

fun RecipeDetailDto.toDomain(): Recipe {
    require(id.isNotBlank() && name.isNotBlank()) { "Recipe details without id/name" }
    return Recipe(
        id = id,
        title = name.trim(),
        // В TheMealDB нет числа порций. Техническая базовая порция = 1,
        // но для расчёта покупок количества надо подтвердить (quantity=null).
        baseServings = 1,
        ingredients = ingredients.map { it.toDomain() },
        steps =
            instructions
                .orEmpty()
                .trim()
                .takeIf { it.isNotBlank() }
                ?.let { listOf(it) } ?: emptyList(),
        imageUrl = imageUrl?.takeIf { it.startsWith("https://") },
    )
}
