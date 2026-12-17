package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.repository.StockRepository

/** Validates a stock batch before persisting its changes. */
class UpdateStockBatchUseCase(
    private val repository: StockRepository,
) {
    /** Validates a stock batch before persisting its changes. */
    suspend operator fun invoke(batch: StockBatch): DomainResult<Unit> {
        validateBatch(batch)?.let { return DomainResult.Failure(it) }
        val previous = repository.getBatch(batch.id) ?: return DomainResult.Failure(DomainError.NotFound("StockBatch", batch.id))
        if (previous.productId !=
            batch.productId
        ) {
            return DomainResult.Failure(DomainError.InvalidInput("productId", "Нельзя менять товар существующей партии"))
        }
        return repository.updateBatch(batch)
    }
}
