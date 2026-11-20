package com.example.freshcook.domain.model

import java.math.BigDecimal
import java.time.LocalDate

enum class StorageKind { FRIDGE, FREEZER, PANTRY }

data class StorageZone(
    val id: String,
    val name: String,
    val kind: StorageKind,
)

data class StorageLocation(
    val id: String,
    val name: String,
)

/** При неизвестном сроке запас пригоден для вычислений только после подтверждения. */
data class StockBatch(
    val id: String,
    val productId: String,
    val quantity: BigDecimal,
    val unit: MeasurementUnit,
    val expiryDate: LocalDate?,
    val storageZoneId: String,
    val confirmedUsableWithoutExpiry: Boolean = false,
    val locationId: String? = null,
) {
    fun isUsable(today: LocalDate): Boolean =
        quantity.signum() > 0 && (expiryDate?.let { !it.isBefore(today) } ?: confirmedUsableWithoutExpiry)
}

/** Продукт и партия в одной доменной проекции; join выполняет слой Data. */
data class StockEntry(
    val product: Product,
    val batch: StockBatch,
)

data class BatchDeduction(
    val batchId: String,
    val quantity: BigDecimal,
)
