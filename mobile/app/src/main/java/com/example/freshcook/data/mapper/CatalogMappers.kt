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

/** Maps the receiver to the corresponding domain model. */
fun RecipeSummaryDto.toDomain(): CatalogRecipeSummary {
    require(id.isNotBlank() && name.isNotBlank()) { "Recipe summary without id/name" }
    return CatalogRecipeSummary(id, name.trim(), imageUrl?.takeIf { it.startsWith("https://") })
}

/**
 * TheMealDB часто отдаёт quantity=null даже при точном значении в measureText.
 * Восстанавливаем только однозначные метрические меры и количество штук.
 * "1 bunch" и "3 tablespoons" остаются исходным текстом до уточнения.
 */
private fun parseExactMeasure(text: String): Pair<BigDecimal, MeasurementUnit>? {
    val match =
        Regex("""^\s*(\d+(?:[.,]\d+)?)\s*([\p{L}.]+)\s*$""")
            .matchEntire(text.lowercase()) ?: return null
    val number = match.groupValues[1].replace(',', '.').toBigDecimalOrNull() ?: return null
    if (number.signum() <= 0) return null
    val unit =
        when (match.groupValues[2].trimEnd('.')) {
            "g", "gram", "grams", "г" -> MeasurementUnit.GRAM
            "kg", "kilogram", "kilograms", "кг" -> MeasurementUnit.KILOGRAM
            "ml", "milliliter", "milliliters", "мл" -> MeasurementUnit.MILLILITER
            "l", "liter", "liters", "л" -> MeasurementUnit.LITER
            "piece", "pieces", "pc", "pcs", "шт" -> MeasurementUnit.PIECE
            else -> return null
        }
    return number to unit
}

/** Неоднозначные единицы не преобразуются в граммы/штуки по догадке. */
fun RecipeIngredientDto.toDomain(): RecipeIngredient {
    require(name.isNotBlank()) { "Ingredient without name" }
    val explicitUnit =
        when (unit?.trim()?.lowercase()) {
            "g", "gram", "grams", "г" -> MeasurementUnit.GRAM
            "kg", "kilogram", "kilograms", "кг" -> MeasurementUnit.KILOGRAM
            "ml", "milliliter", "milliliters", "мл" -> MeasurementUnit.MILLILITER
            "l", "liter", "liters", "л" -> MeasurementUnit.LITER
            "piece", "pieces", "pcs", "шт", "шт." -> MeasurementUnit.PIECE
            else -> MeasurementUnit.UNKNOWN
        }
    val parsed = parseExactMeasure(measureText)
    val resolvedUnit = if (explicitUnit == MeasurementUnit.UNKNOWN) parsed?.second ?: explicitUnit else explicitUnit
    val explicitQuantity = quantity?.takeIf { it > 0 }?.let { BigDecimal(it.toString()) }
    val resolvedQuantity =
        when {
            resolvedUnit == MeasurementUnit.UNKNOWN -> null
            explicitQuantity != null -> explicitQuantity
            parsed?.second == resolvedUnit -> parsed.first
            else -> null
        }
    return RecipeIngredient(
        name = name.trim(),
        quantity = resolvedQuantity,
        unit = resolvedUnit,
        originalMeasureText = measureText.ifBlank { null },
    )
}

/** Maps the receiver to the corresponding domain model. */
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
