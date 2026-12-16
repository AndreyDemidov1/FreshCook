package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.BuiltInProductCategories
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.repository.ProductStockWriter

/** Редактирование партии вместе с общей карточкой товара. */
class EditProductStockUseCase(
    private val writer: ProductStockWriter,
    private val validate: ValidateProductInputUseCase,
) {
    /** Validates changes and updates the product and its stock batch together. */
    suspend operator fun invoke(
        entry: StockEntry,
        name: String,
        quantity: String,
        unit: MeasurementUnit,
        storage: String,
        expiry: String,
        withoutExpiry: Boolean,
        categoryId: String?,
        gtin: String = entry.product.gtin.orEmpty(),
        customImageUri: String? = entry.product.customImageUri,
    ): DomainResult<Unit> {
        if (categoryId != null && BuiltInProductCategories.entries.none { it.id == categoryId }) {
            return DomainResult.Failure(DomainError.InvalidInput("category", "Выбери категорию"))
        }
        val valid =
            when (
                val result =
                    validate(
                        name,
                        quantity,
                        unit,
                        storage,
                        expiry,
                        gtin,
                        withoutExpiry,
                    )
            ) {
                is DomainResult.Success -> result.value
                is DomainResult.Failure -> return result
            }
        return writer.update(
            entry.product.copy(name = valid.name, categoryId = categoryId, gtin = valid.gtin, customImageUri = customImageUri),
            entry.batch.copy(
                quantity = valid.quantity,
                unit = valid.unit,
                storageZoneId = valid.storageZoneId,
                expiryDate = valid.expiryDate,
                confirmedUsableWithoutExpiry = valid.confirmedWithoutExpiry,
            ),
        )
    }
}

/** Removes a stock batch and lets the writer clean up an unused product. */
class DeleteProductStockUseCase(
    private val writer: ProductStockWriter,
) {
    /** Removes a stock batch and lets the writer clean up an unused product. */
    suspend operator fun invoke(batchId: String): DomainResult<Unit> {
        if (batchId.isBlank()) {
            return DomainResult.Failure(DomainError.InvalidInput("batchId", "Партия не указана"))
        }
        return writer.delete(batchId)
    }
}
