package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.model.UnitFamily
import com.example.freshcook.domain.repository.ProductRepository
import com.example.freshcook.domain.repository.StockRepository

/** Validates a stock batch before adding it to the pantry. */
class AddStockBatchUseCase(
    private val stockRepository: StockRepository,
    private val productRepository: ProductRepository,
) {
    /** Validates a stock batch before adding it to the pantry. */
    suspend operator fun invoke(batch: StockBatch): DomainResult<Unit> {
        validateBatch(batch)?.let { return DomainResult.Failure(it) }
        if (productRepository.getProduct(batch.productId) == null) {
            return DomainResult.Failure(DomainError.NotFound("Product", batch.productId))
        }
        if (stockRepository.getBatch(batch.id) != null) return DomainResult.Failure(DomainError.Conflict("Партия уже существует"))
        return stockRepository.addBatch(batch)
    }
}

/** Checks a stock batch and returns a domain error if its values are invalid. */
internal fun validateBatch(batch: StockBatch): DomainError? =
    when {
        batch.id.isBlank() || batch.productId.isBlank() -> DomainError.InvalidInput("id", "Отсутствует ID партии или продукта")
        batch.storageZoneId.isBlank() -> DomainError.InvalidInput("storageZoneId", "Не указано место хранения")
        batch.quantity.signum() < 0 -> DomainError.InvalidInput("quantity", "Остаток не может быть отрицательным")
        batch.unit.family == UnitFamily.UNRESOLVED -> DomainError.InvalidInput("unit", "Для партии требуется точная единица измерения")
        else -> null
    }
