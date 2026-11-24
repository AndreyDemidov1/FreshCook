package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.BatchDeduction
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.model.StockEntry
import kotlinx.coroutines.flow.Flow

interface StockRepository {
    fun observeBatches(): Flow<List<StockBatch>>

    /** Живой список партий вместе с данными продукта (без зависимости от Room). */
    fun observeEntries(): Flow<List<StockEntry>>

    suspend fun getBatches(): List<StockBatch>

    suspend fun getEntries(): List<StockEntry>

    suspend fun getBatch(id: String): StockBatch?

    suspend fun addBatch(batch: StockBatch): DomainResult<Unit>

    suspend fun updateBatch(batch: StockBatch): DomainResult<Unit>

    suspend fun deleteBatch(id: String): DomainResult<Unit>

    /** Атомарное списание: Data должна проверить остатки и сохранить ВСЕ изменения в одной транзакции. */
    suspend fun deductAtomically(deductions: List<BatchDeduction>): DomainResult<Unit>
}
