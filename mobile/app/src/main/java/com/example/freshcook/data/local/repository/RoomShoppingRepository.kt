package com.example.freshcook.data.local.repository

import androidx.room3.withWriteTransaction
import com.example.freshcook.data.local.db.FreshCookDatabase
import com.example.freshcook.data.local.db.ShoppingDao
import com.example.freshcook.data.local.mapper.toDomain
import com.example.freshcook.data.local.mapper.toEntity
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.ShoppingItem
import com.example.freshcook.domain.model.ShoppingSource
import com.example.freshcook.domain.repository.ShoppingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Room-backed implementation of the shopping repository contract. */
class RoomShoppingRepository
    @Inject
    constructor(
        private val db: FreshCookDatabase,
        private val dao: ShoppingDao,
    ) : ShoppingRepository {
        /** Observes changes to the shopping list. */
        override fun observeItems(): Flow<List<ShoppingItem>> = dao.observe().map { rows -> rows.map { it.toDomain() } }

        /** Reads the current shopping items. */
        override suspend fun getItems(): List<ShoppingItem> = dao.getAll().map { it.toDomain() }

        /** Replaces generated shopping items without removing manual entries. */
        override suspend fun replaceGeneratedItems(items: List<ShoppingItem>): DomainResult<Unit> =
            writeSafely {
                if (items.any { it.source != ShoppingSource.GENERATED || it.quantity.signum() <= 0 } ||
                    items.map { it.id }.distinct().size != items.size
                ) {
                    return@writeSafely DomainResult.Failure(DomainError.InvalidInput("items", "Некорректные сгенерированные покупки"))
                }
                db.withWriteTransaction<DomainResult<Unit>> {
                    // Исключаем перезапись ручных покупок даже при совпадении ID.
                    val manualIds =
                        dao
                            .getAll()
                            .filter { it.source == ShoppingSource.MANUAL.name }
                            .map { it.id }
                            .toSet()
                    if (items.any { it.id in manualIds }) {
                        return@withWriteTransaction DomainResult.Failure(DomainError.Conflict("ID совпадает с ручной покупкой"))
                    }
                    dao.deleteGenerated()
                    dao.insertAll(items.map { it.toEntity() })
                    DomainResult.Success(Unit)
                }
            }

        /** Persists a manually entered shopping item. */
        override suspend fun saveManualItem(item: ShoppingItem): DomainResult<Unit> =
            writeSafely {
                if (item.source != ShoppingSource.MANUAL || item.quantity.signum() <= 0 || item.id.isBlank()) {
                    return@writeSafely DomainResult.Failure(DomainError.InvalidInput("item", "Некорректная ручная покупка"))
                }
                val existing = dao.getById(item.id)
                if (existing != null && existing.source == ShoppingSource.GENERATED.name) {
                    return@writeSafely DomainResult.Failure(DomainError.Conflict("ID занят сгенерированной покупкой"))
                }
                dao.upsert(item.toEntity())
                DomainResult.Success(Unit)
            }

        /** Removes a manually entered shopping item. */
        override suspend fun deleteManualItem(id: String): DomainResult<Unit> =
            writeSafely {
                if (dao.deleteManual(id) == 0) {
                    DomainResult.Failure(DomainError.NotFound("ShoppingItem", id))
                } else {
                    DomainResult.Success(Unit)
                }
            }

        /** Updates the checked state of a manual shopping item. */
        override suspend fun setManualChecked(
            id: String,
            checked: Boolean,
        ): DomainResult<Unit> =
            writeSafely {
                if (dao.setManualChecked(id, checked) == 0) {
                    DomainResult.Failure(DomainError.NotFound("ShoppingItem", id))
                } else {
                    DomainResult.Success(Unit)
                }
            }

        /** Updates the checked state of a generated shopping item. */
        override suspend fun setGeneratedChecked(
            id: String,
            checked: Boolean,
        ): DomainResult<Unit> =
            writeSafely {
                if (dao.setGeneratedChecked(id, checked) == 0) {
                    DomainResult.Failure(DomainError.NotFound("ShoppingItem", id))
                } else {
                    DomainResult.Success(Unit)
                }
            }
    }
