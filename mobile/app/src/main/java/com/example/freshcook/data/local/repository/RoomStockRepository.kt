package com.example.freshcook.data.local.repository

import androidx.room3.withReadTransaction
import androidx.room3.withWriteTransaction
import com.example.freshcook.data.local.db.FreshCookDatabase
import com.example.freshcook.data.local.db.ProductDao
import com.example.freshcook.data.local.db.StockDao
import com.example.freshcook.data.local.mapper.toDomain
import com.example.freshcook.data.local.mapper.toEntity
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.BatchDeduction
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import javax.inject.Inject

class RoomStockRepository
    @Inject
    constructor(
        private val db: FreshCookDatabase,
        private val dao: StockDao,
        private val products: ProductDao,
    ) : StockRepository {
        override fun observeBatches(): Flow<List<StockBatch>> = dao.observeAll().map { rows -> rows.map { it.toDomain() } }

        override fun observeEntries(): Flow<List<StockEntry>> =
            combine(dao.observeAll(), products.observeAll()) { batches, productRows ->
                val byId = productRows.associateBy { it.id }
                batches.mapNotNull { batch ->
                    byId[batch.productId]?.let { product -> StockEntry(product.toDomain(), batch.toDomain()) }
                }
            }

        override suspend fun getBatches(): List<StockBatch> = dao.getAll().map { it.toDomain() }

        override suspend fun getBatch(id: String): StockBatch? = dao.getById(id)?.toDomain()

        override suspend fun getEntries(): List<StockEntry> {
            // Читаем согласованный снимок товаров и партий одной транзакцией.
            return db.withReadTransaction {
                val byId = products.getAll().associateBy { it.id }
                dao.getAll().mapNotNull { row ->
                    byId[row.productId]?.let { StockEntry(it.toDomain(), row.toDomain()) }
                }
            }
        }

        override suspend fun addBatch(batch: StockBatch): DomainResult<Unit> =
            writeSafely {
                validateBatch(batch)?.let { return@writeSafely DomainResult.Failure(it) }
                if (products.getById(batch.productId) == null) {
                    return@writeSafely DomainResult.Failure(DomainError.NotFound("Product", batch.productId))
                }
                if (dao.getById(batch.id) != null) {
                    return@writeSafely DomainResult.Failure(DomainError.Conflict("Партия уже существует"))
                }
                dao.insert(batch.toEntity())
                DomainResult.Success(Unit)
            }

        override suspend fun updateBatch(batch: StockBatch): DomainResult<Unit> =
            writeSafely {
                validateBatch(batch)?.let { return@writeSafely DomainResult.Failure(it) }
                val original =
                    dao.getById(batch.id)
                        ?: return@writeSafely DomainResult.Failure(DomainError.NotFound("StockBatch", batch.id))
                if (original.productId != batch.productId) {
                    return@writeSafely DomainResult.Failure(DomainError.InvalidInput("productId", "Нельзя менять продукт партии"))
                }
                dao.update(batch.toEntity())
                DomainResult.Success(Unit)
            }

        override suspend fun deleteBatch(id: String): DomainResult<Unit> =
            writeSafely {
                if (dao.delete(id) == 0) {
                    DomainResult.Failure(DomainError.NotFound("StockBatch", id))
                } else {
                    DomainResult.Success(Unit)
                }
            }

        override suspend fun deductAtomically(deductions: List<BatchDeduction>): DomainResult<Unit> =
            writeSafely {
                if (deductions.isEmpty() || deductions.map { it.batchId }.distinct().size != deductions.size ||
                    deductions.any { it.quantity.signum() <= 0 }
                ) {
                    return@writeSafely DomainResult.Failure(DomainError.InvalidInput("deductions", "Некорректное списание"))
                }
                db.withWriteTransaction<DomainResult<Unit>> {
                    // Сначала проверяем ВСЕ остатки, затем обновляем ВСЕ партии.
                    // При конфликте частичное списание не производится.
                    val updated = mutableListOf<com.example.freshcook.data.local.db.StockBatchEntity>()
                    for (deduction in deductions) {
                        val batch =
                            dao.getById(deduction.batchId)
                                ?: return@withWriteTransaction DomainResult.Failure(DomainError.NotFound("StockBatch", deduction.batchId))
                        val balance = BigDecimal(batch.quantity)
                        if (balance < deduction.quantity) {
                            return@withWriteTransaction DomainResult.Failure(
                                DomainError.Conflict("Недостаточно продукта в партии ${batch.id}"),
                            )
                        }
                        updated += batch.copy(quantity = balance.subtract(deduction.quantity).toPlainString())
                    }
                    updated.forEach { dao.update(it) }
                    DomainResult.Success(Unit)
                }
            }

        private fun validateBatch(batch: StockBatch): DomainError? =
            when {
                batch.id.isBlank() -> DomainError.InvalidInput("id", "Пустой ID партии")
                batch.productId.isBlank() -> DomainError.InvalidInput("productId", "Пустой ID продукта")
                batch.storageZoneId.isBlank() -> DomainError.InvalidInput("storageZoneId", "Не указано место хранения")
                batch.quantity.signum() <= 0 -> DomainError.InvalidInput("quantity", "Количество должно быть положительным")
                else -> null
            }
    }
