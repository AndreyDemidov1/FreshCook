package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.ShoppingItem
import kotlinx.coroutines.flow.Flow

/** Domain contract for generated and manually entered shopping items. */
interface ShoppingRepository {
    /** Observes changes to the shopping list. */
    fun observeItems(): Flow<List<ShoppingItem>>

    /** Reads the current shopping items. */
    suspend fun getItems(): List<ShoppingItem>

    /** Заменить ТОЛЬКО GENERATED в одной транзакции; MANUAL оставить неизменными. */
    suspend fun replaceGeneratedItems(items: List<ShoppingItem>): DomainResult<Unit>

    /** Persists a manually entered shopping item. */
    suspend fun saveManualItem(item: ShoppingItem): DomainResult<Unit>

    /** Removes a manually entered shopping item. */
    suspend fun deleteManualItem(id: String): DomainResult<Unit>

    /** Updates the checked state of a manual shopping item. */
    suspend fun setManualChecked(
        id: String,
        checked: Boolean,
    ): DomainResult<Unit>

    /** Покупки из плана можно отмечать выполненными, но нельзя редактировать вручную. */
    suspend fun setGeneratedChecked(
        id: String,
        checked: Boolean,
    ): DomainResult<Unit>
}
