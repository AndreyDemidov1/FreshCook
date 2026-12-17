package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Product

/** Domain contract for local product lookup, remote GTIN lookup and product persistence. */
interface ProductRepository {
    /** Сначала Room, независимо от сети. */
    suspend fun findLocalByGtin(gtin: String): Product?

    /** API; Offline/RemoteFailure возвращаются явным DomainResult.Failure. */
    suspend fun fetchRemoteByGtin(gtin: String): DomainResult<Product?>

    /** Reads a product by identifier, returning null when absent. */
    suspend fun getProduct(id: String): Product?

    /** Persists product information. */
    suspend fun saveProduct(product: Product): DomainResult<Unit>
}
