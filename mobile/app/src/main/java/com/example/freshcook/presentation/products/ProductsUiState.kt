package com.example.freshcook.presentation.products

import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.presentation.ui.components.FreshnessStatus
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** State model used to render products. */
sealed interface ProductsUiState {
    /** Represents an in-progress request or initial load. */
    data object Loading : ProductsUiState

    /** Represents an empty collection. */
    data object Empty : ProductsUiState

    /** Represents successfully loaded content. */
    data class Content(
        val products: List<StockProductUi>,
        val uniqueProductCount: Int,
        val attentionProductCount: Int,
    ) : ProductsUiState

    /** Represents a failure that can be presented to the user. */
    data class Error(
        val message: String,
    ) : ProductsUiState
}

/** Presentation model combining pantry product information with stock display details. */
data class StockProductUi(
    val batchId: String,
    val productId: String,
    val name: String,
    val quantityText: String,
    val expiryText: String,
    val imageUrl: String?,
    val status: FreshnessStatus,
    val categoryId: String? = null,
)

/** Форматирование UI: нулевые остатки скрыты, просроченные не считаются пригодными. */
internal fun stockToUiState(
    entries: List<StockEntry>,
    today: LocalDate,
): ProductsUiState {
    val visible = entries.filter { it.batch.quantity.signum() > 0 }
    if (visible.isEmpty()) return ProductsUiState.Empty
    val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    val products =
        visible
            .sortedWith(
                compareBy<StockEntry> { it.batch.expiryDate == null }
                    .thenBy { it.batch.expiryDate }
                    .thenBy { it.product.name },
            ).map { entry ->
                val expiry = entry.batch.expiryDate
                val status =
                    when {
                        expiry == null -> FreshnessStatus.UNKNOWN
                        expiry.isBefore(today) -> FreshnessStatus.EXPIRED
                        !expiry.isAfter(today.plusDays(3)) -> FreshnessStatus.EXPIRING
                        else -> FreshnessStatus.FRESH
                    }
                StockProductUi(
                    batchId = entry.batch.id,
                    productId = entry.product.id,
                    name = entry.product.name,
                    quantityText = "${entry.batch.quantity.stripTrailingZeros().toPlainString()} ${entry.batch.unit.displayName()}",
                    expiryText = expiry?.format(dateFormatter)?.let { "до $it" }.orEmpty(),
                    imageUrl = entry.product.customImageUri ?: entry.product.imageUrl,
                    status = status,
                    categoryId = entry.product.categoryId,
                )
            }
    val attentionIds =
        products
            .filter { it.status == FreshnessStatus.EXPIRING || it.status == FreshnessStatus.EXPIRED }
            .map { it.productId }
            .toSet()
    return ProductsUiState.Content(
        products = products,
        uniqueProductCount = products.map { it.productId }.toSet().size,
        attentionProductCount = attentionIds.size,
    )
}

private fun MeasurementUnit.displayName(): String =
    when (this) {
        MeasurementUnit.GRAM -> "г"
        MeasurementUnit.KILOGRAM -> "кг"
        MeasurementUnit.MILLILITER -> "мл"
        MeasurementUnit.LITER -> "л"
        MeasurementUnit.PIECE -> "шт"
        MeasurementUnit.CUP -> "чаш."
        MeasurementUnit.TABLESPOON -> "ст. л."
        MeasurementUnit.TEASPOON -> "ч. л."
        MeasurementUnit.TO_TASTE -> "по вкусу"
        MeasurementUnit.UNKNOWN -> "ед."
    }
