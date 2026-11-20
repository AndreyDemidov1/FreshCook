package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Product

interface ProductRepository {
    /** Сначала Room, независимо от сети. */
    suspend fun findLocalByGtin(gtin: String): Product?

    /** API; Offline/RemoteFailure возвращаются явным DomainResult.Failure. */
    suspend fun fetchRemoteByGtin(gtin: String): DomainResult<Product?>

    suspend fun getProduct(id: String): Product?

    suspend fun saveProduct(product: Product): DomainResult<Unit>
}
