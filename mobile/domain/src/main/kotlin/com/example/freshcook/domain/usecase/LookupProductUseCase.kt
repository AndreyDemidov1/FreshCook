package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.common.isValidGtin
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.repository.ProductRepository

/** Validates GTIN, checks local storage first and caches a successful remote lookup. */
class LookupProductUseCase(
    private val repository: ProductRepository,
) {
    /** Validates GTIN, checks local storage first and caches a successful remote lookup. */
    suspend operator fun invoke(gtin: String): DomainResult<Product> {
        val code = gtin.trim()
        if (!isValidGtin(code)) {
            return DomainResult.Failure(
                DomainError.InvalidInput("gtin", "Укажи GTIN из 8, 12, 13 или 14 цифр с верной контрольной цифрой"),
            )
        }
        repository.findLocalByGtin(code)?.let { return DomainResult.Success(it) }
        return when (val remote = repository.fetchRemoteByGtin(code)) {
            is DomainResult.Failure -> {
                remote
            }

            is DomainResult.Success -> {
                val product = remote.value ?: return DomainResult.Failure(DomainError.NotFound("Product", code))
                when (val saved = repository.saveProduct(product)) {
                    is DomainResult.Success -> DomainResult.Success(product)
                    is DomainResult.Failure -> saved
                }
            }
        }
    }
}
