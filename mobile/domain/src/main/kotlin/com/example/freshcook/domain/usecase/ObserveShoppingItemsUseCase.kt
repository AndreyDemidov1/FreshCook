package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.model.ShoppingItem
import com.example.freshcook.domain.repository.ShoppingRepository
import kotlinx.coroutines.flow.Flow

/** Наблюдение за списком покупок без зависимости Presentation от Room. */
class ObserveShoppingItemsUseCase(
    private val repository: ShoppingRepository,
) {
    operator fun invoke(): Flow<List<ShoppingItem>> = repository.observeItems()
}
