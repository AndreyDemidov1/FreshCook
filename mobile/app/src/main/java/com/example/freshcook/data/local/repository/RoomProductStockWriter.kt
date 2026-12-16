package com.example.freshcook.data.local.repository

import androidx.room3.withWriteTransaction
import com.example.freshcook.data.local.db.FreshCookDatabase
import com.example.freshcook.data.local.db.ProductDao
import com.example.freshcook.data.local.db.StockDao
import com.example.freshcook.data.local.mapper.toEntity
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.repository.ProductStockWriter
import javax.inject.Inject

/** Продукт и партия сохраняются за одну Room-транзакцию. */
class RoomProductStockWriter
    @Inject
    constructor(
        private val database: FreshCookDatabase,
        private val products: ProductDao,
        private val stock: StockDao,
    ) : ProductStockWriter {
        /** Persists the product and its initial stock batch in one Room transaction. */
        override suspend fun create(
            product: Product,
            batch: StockBatch,
        ): DomainResult<Unit> =
            writeSafely {
                if (batch.productId != product.id) {
                    return@writeSafely DomainResult.Failure(DomainError.InvalidInput("productId", "Не совпадает продукт партии"))
                }
                database.withWriteTransaction {
                    // Сканирование могло ранее закешировать продукт с тем же GTIN без партии.
                    // Повторное добавление должно создать новую партию, а не дублировать уникальный GTIN.
                    val existing = product.gtin?.let { products.getByGtin(it) }
                    val stableProduct =
                        if (existing == null) {
                            product
                        } else {
                            product.copy(
                                id = existing.id,
                                customImageUri = product.customImageUri ?: existing.customImageUri,
                                imageUrl = product.imageUrl ?: existing.imageUrl,
                            )
                        }
                    products.upsert(stableProduct.toEntity())
                    stock.insert(batch.copy(productId = stableProduct.id).toEntity())
                }
                DomainResult.Success(Unit)
            }

        /** Updates the product and stock batch together in a Room transaction. */
        override suspend fun update(
            product: Product,
            batch: StockBatch,
        ): DomainResult<Unit> =
            writeSafely {
                database.withWriteTransaction<DomainResult<Unit>> {
                    val existingBatch =
                        stock.getById(batch.id)
                            ?: return@withWriteTransaction DomainResult.Failure(DomainError.NotFound("StockBatch", batch.id))
                    if (existingBatch.productId != product.id || batch.productId != product.id) {
                        return@withWriteTransaction DomainResult.Failure(
                            DomainError.InvalidInput("productId", "Нельзя менять продукт партии"),
                        )
                    }
                    if (products.getById(product.id) == null) {
                        return@withWriteTransaction DomainResult.Failure(DomainError.NotFound("Product", product.id))
                    }
                    val barcodeOwner = product.gtin?.let { products.getByGtin(it) }
                    if (barcodeOwner != null && barcodeOwner.id != product.id) {
                        return@withWriteTransaction DomainResult.Failure(
                            DomainError.InvalidInput("gtin", "Этот штрихкод уже принадлежит другому продукту"),
                        )
                    }
                    products.upsert(product.toEntity())
                    stock.update(batch.toEntity())
                    DomainResult.Success(Unit)
                }
            }

        /** Removes the batch and deletes an unreferenced product in a Room transaction. */
        override suspend fun delete(batchId: String): DomainResult<Unit> =
            writeSafely {
                database.withWriteTransaction<DomainResult<Unit>> {
                    val batch =
                        stock.getById(batchId)
                            ?: return@withWriteTransaction DomainResult.Failure(DomainError.NotFound("StockBatch", batchId))
                    stock.delete(batchId)
                    if (stock.countForProduct(batch.productId) == 0) {
                        products.delete(batch.productId)
                    }
                    DomainResult.Success(Unit)
                }
            }
    }
