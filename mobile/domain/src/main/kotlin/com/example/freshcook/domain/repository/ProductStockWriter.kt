package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.StockBatch

/** Атомарно создаёт продукт вместе с партией, без частичного сохранения. */
interface ProductStockWriter {
    /** Creates the product and its initial batch atomically. */
    suspend fun create(
        product: Product,
        batch: StockBatch,
    ): DomainResult<Unit>

    /** Изменяет карточку и партию одной транзакцией. */
    suspend fun update(
        product: Product,
        batch: StockBatch,
    ): DomainResult<Unit>

    /** Удаляет партию и очищает карточку только если других партий нет. */
    suspend fun delete(batchId: String): DomainResult<Unit>
}
