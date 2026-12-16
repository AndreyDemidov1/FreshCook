package com.example.freshcook.domain.model

import java.math.BigDecimal
import java.time.LocalDate

/** Type of storage location used for a stock batch. */
enum class StorageKind { FRIDGE, FREEZER, PANTRY }

/** Available storage zone information. */
data class StorageZone(
    val id: String,
    val name: String,
    val kind: StorageKind,
)

/** Storage location assigned to a stock batch. */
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
    /** Requires positive stock and an unexpired date, or explicit confirmation when the expiry date is unknown. */
    fun isUsable(today: LocalDate): Boolean =
        quantity.signum() > 0 && (expiryDate?.let { !it.isBefore(today) } ?: confirmedUsableWithoutExpiry)
}

/** Продукт и партия в одной доменной проекции; join выполняет слой Data. */
data class StockEntry(
    val product: Product,
    val batch: StockBatch,
)

/** Requested quantity to deduct from a specific stock batch. */
data class BatchDeduction(
    val batchId: String,
    val quantity: BigDecimal,
)
