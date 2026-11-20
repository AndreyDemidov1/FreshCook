package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.ShoppingItem
import com.example.freshcook.domain.model.ShoppingSource
import com.example.freshcook.domain.repository.ShoppingRepository

/** Атомарно заменяет только GENERATED; ручные покупки не затрагиваются. */
class GenerateShoppingListUseCase(
    private val calculator: CalculateMissingIngredientsUseCase,
    private val shopping: ShoppingRepository,
) {
    suspend operator fun invoke(): DomainResult<List<ShoppingItem>> {
        val calculation =
            when (val result = calculator()) {
                is DomainResult.Failure -> return result
                is DomainResult.Success -> result.value
            }
        val generated =
            calculation.missing.map { missing ->
                ShoppingItem(
                    id = "generated:${missing.productId ?: missing.name.trim().lowercase()}:${missing.unit.name}",
                    name = missing.name,
                    quantity = missing.quantity,
                    unit = missing.unit,
                    productId = missing.productId,
                    source = ShoppingSource.GENERATED,
                )
            }
        return when (val saved = shopping.replaceGeneratedItems(generated)) {
            is DomainResult.Failure -> saved
            is DomainResult.Success -> DomainResult.Success(generated)
        }
    }
}
