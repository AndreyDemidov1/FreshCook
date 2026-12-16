package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.BatchDeduction
import com.example.freshcook.domain.repository.StockRepository

/** Should: вызывается только после явного подтверждения фактического расхода. */
class ConfirmCookingUseCase(
    private val stock: StockRepository,
) {
    /** Requires explicit confirmation before applying the requested stock deductions. */
    suspend operator fun invoke(
        deductions: List<BatchDeduction>,
        confirmed: Boolean,
    ): DomainResult<Unit> {
        if (!confirmed) return DomainResult.Failure(DomainError.InvalidInput("confirmed", "Списание не подтверждено"))
        if (deductions.isEmpty()) return DomainResult.Failure(DomainError.InvalidInput("deductions", "Нет данных о расходе"))
        if (deductions.map { it.batchId }.distinct().size != deductions.size) {
            return DomainResult.Failure(DomainError.Conflict("Одна партия указана несколько раз"))
        }
        for (deduction in deductions) {
            if (deduction.quantity.signum() <= 0) {
                return DomainResult.Failure(DomainError.InvalidInput("quantity", "Списание должно быть положительным"))
            }
            val batch =
                stock.getBatch(deduction.batchId)
                    ?: return DomainResult.Failure(DomainError.NotFound("StockBatch", deduction.batchId))
            if (deduction.quantity > batch.quantity) {
                return DomainResult.Failure(DomainError.InvalidInput("quantity", "Недостаточно продукта в партии ${batch.id}"))
            }
        }
        return stock.deductAtomically(deductions)
    }
}
