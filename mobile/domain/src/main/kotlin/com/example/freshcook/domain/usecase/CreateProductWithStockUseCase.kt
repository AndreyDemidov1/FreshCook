package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.BuiltInProductCategories
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.repository.ProductStockWriter
import java.util.UUID

/** Validates input and creates a product and stock batch through an atomic writer. */
class CreateProductWithStockUseCase(
    private val writer: ProductStockWriter,
    private val validate: ValidateProductInputUseCase,
) {
    /** Validates input and creates a product and stock batch through an atomic writer. */
    suspend operator fun invoke(
        name: String,
        quantity: String,
        unit: MeasurementUnit,
        storage: String,
        expiry: String,
        gtin: String = "",
        confirmedWithoutExpiry: Boolean = false,
        categoryId: String? = null,
        customImageUri: String? = null,
    ): DomainResult<Unit> {
        val input =
            when (val result = validate(name, quantity, unit, storage, expiry, gtin, confirmedWithoutExpiry)) {
                is DomainResult.Success -> result.value
                is DomainResult.Failure -> return result
            }
        if (categoryId != null && BuiltInProductCategories.entries.none { it.id == categoryId }) {
            return DomainResult.Failure(DomainError.InvalidInput("category", "Выбери категорию продукта"))
        }
        val product =
            Product(
                UUID.randomUUID().toString(),
                input.name,
                categoryId = categoryId,
                gtin = input.gtin,
                customImageUri = customImageUri?.takeIf { it.isNotBlank() },
            )
        val batch =
            StockBatch(
                UUID.randomUUID().toString(),
                product.id,
                input.quantity,
                input.unit,
                input.expiryDate,
                input.storageZoneId,
                input.confirmedWithoutExpiry,
            )
        return writer.create(product, batch)
    }
}
