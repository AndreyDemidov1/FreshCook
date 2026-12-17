package com.example.freshcook.data.local.repository

import com.example.freshcook.data.local.db.ProductDao
import com.example.freshcook.data.local.mapper.toDomain
import com.example.freshcook.data.local.mapper.toEntity
import com.example.freshcook.data.remote.RemoteCatalogDataSource
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.repository.ProductRepository
import javax.inject.Inject

/** Room-backed implementation of the product repository contract. */
class RoomProductRepository
    @Inject
    constructor(
        private val dao: ProductDao,
        private val remote: RemoteCatalogDataSource,
    ) : ProductRepository {
        /** Looks up a product by GTIN in local storage without a remote request. */
        override suspend fun findLocalByGtin(gtin: String): Product? = dao.getByGtin(gtin)?.toDomain()

        /** Reads a product by identifier, returning null when absent. */
        override suspend fun getProduct(id: String): Product? = dao.getById(id)?.toDomain()

        /** Persists product information. */
        override suspend fun saveProduct(product: Product): DomainResult<Unit> =
            writeSafely {
                if (product.id.isBlank() || product.name.isBlank()) {
                    return@writeSafely DomainResult.Failure(DomainError.InvalidInput("product", "Некорректный продукт"))
                }
                val existing = product.gtin?.let { dao.getByGtin(it) }
                // Сохраняем ID и пользовательские данные при повторном обращении к API.
                val stable =
                    if (existing != null && existing.id != product.id) {
                        product.copy(
                            id = existing.id,
                            categoryId = existing.categoryId ?: product.categoryId,
                            customImageUri = existing.customImageUri ?: product.customImageUri,
                        )
                    } else {
                        product
                    }
                dao.upsert(stable.toEntity())
                DomainResult.Success(Unit)
            }

        /** Requests product information for a GTIN from the remote catalog. */
        override suspend fun fetchRemoteByGtin(gtin: String): DomainResult<Product?> {
            return when (val result = remote.findProduct(gtin)) {
                is DomainResult.Success -> {
                    DomainResult.Success(result.value)
                }

                is DomainResult.Failure -> {
                    if (result.error == DomainError.Offline || result.error == DomainError.RequestTimeout) {
                        val cached = findLocalByGtin(gtin)
                        if (cached != null) return DomainResult.Success(cached)
                    }
                    result
                }
            }
        }
    }
