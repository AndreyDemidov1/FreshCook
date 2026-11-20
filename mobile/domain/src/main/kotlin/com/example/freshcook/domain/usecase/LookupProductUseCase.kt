package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.repository.ProductRepository

class LookupProductUseCase(
    private val repository: ProductRepository,
) {
    suspend operator fun invoke(gtin: String): DomainResult<Product> {
        val code = gtin.trim()
        if (code.length !in 8..14 || !code.all(Char::isDigit)) {
            return DomainResult.Failure(DomainError.InvalidInput("gtin", "Ожидается числовой GTIN (8–14 цифр)"))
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
