package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow

/** Чтение локальных остатков через доменный контракт; сеть не требуется. */
class ObserveStockEntriesUseCase(
    private val repository: StockRepository,
) {
    /** Observes pantry entries containing products and their stock batches. */
    operator fun invoke(): Flow<List<StockEntry>> = repository.observeEntries()
}
