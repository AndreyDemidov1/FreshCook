package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.ShoppingItem
import kotlinx.coroutines.flow.Flow

interface ShoppingRepository {
    fun observeItems(): Flow<List<ShoppingItem>>

    suspend fun getItems(): List<ShoppingItem>

    /** Заменить ТОЛЬКО GENERATED в одной транзакции; MANUAL оставить неизменными. */
    suspend fun replaceGeneratedItems(items: List<ShoppingItem>): DomainResult<Unit>

    suspend fun saveManualItem(item: ShoppingItem): DomainResult<Unit>

    suspend fun deleteManualItem(id: String): DomainResult<Unit>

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
