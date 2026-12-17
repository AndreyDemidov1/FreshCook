package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.BatchDeduction
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.model.StockEntry
import kotlinx.coroutines.flow.Flow

/** Domain contract for observing, modifying and atomically deducting stock batches. */
interface StockRepository {
    /** Observes changes to stored stock batches. */
    fun observeBatches(): Flow<List<StockBatch>>

    /** Живой список партий вместе с данными продукта (без зависимости от Room). */
    fun observeEntries(): Flow<List<StockEntry>>

    /** Reads the current stock batches. */
    suspend fun getBatches(): List<StockBatch>

    /** Reads the current stock entries with product information. */
    suspend fun getEntries(): List<StockEntry>

    /** Reads a stock batch by identifier, or null when absent. */
    suspend fun getBatch(id: String): StockBatch?

    /** Adds a stock batch. */
    suspend fun addBatch(batch: StockBatch): DomainResult<Unit>

    /** Persists changes to a stock batch. */
    suspend fun updateBatch(batch: StockBatch): DomainResult<Unit>

    /** Deletes a stock batch by identifier. */
    suspend fun deleteBatch(id: String): DomainResult<Unit>

    /** Атомарное списание: Data должна проверить остатки и сохранить ВСЕ изменения в одной транзакции. */
    suspend fun deductAtomically(deductions: List<BatchDeduction>): DomainResult<Unit>
}
