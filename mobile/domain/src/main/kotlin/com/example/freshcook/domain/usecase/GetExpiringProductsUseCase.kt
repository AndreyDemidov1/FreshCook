package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.repository.StockRepository
import java.time.Clock
import java.time.LocalDate

/** Result containing batches classified by their expiry dates. */
data class ExpiringBatches(
    val expiring: List<StockBatch>,
    val expired: List<StockBatch>,
    /** Все партии с известной датой, включая будущие: для календаря. */
    val calendar: List<StockBatch>,
)

/** Просроченные показываются отдельно, неизвестный срок не считается истекающим. */
class GetExpiringProductsUseCase(
    private val repository: StockRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) {
    /** Classifies stock batches by expiry date using the configured warning interval. */
    suspend operator fun invoke(warningDays: Long = 3): DomainResult<ExpiringBatches> {
        if (warningDays < 0) return DomainResult.Failure(DomainError.InvalidInput("warningDays", "Число дней не может быть отрицательным"))
        val today = LocalDate.now(clock)
        val dated = repository.getBatches().filter { it.quantity.signum() > 0 && it.expiryDate != null }
        val expired = dated.filter { it.expiryDate!!.isBefore(today) }.sortedBy { it.expiryDate }
        val expiring =
            dated
                .filter {
                    !it.expiryDate!!.isBefore(today) && !it.expiryDate.isAfter(today.plusDays(warningDays))
                }.sortedBy { it.expiryDate }
        return DomainResult.Success(ExpiringBatches(expiring, expired, dated.sortedBy { it.expiryDate }))
    }
}
