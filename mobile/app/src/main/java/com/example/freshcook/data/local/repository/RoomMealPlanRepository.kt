package com.example.freshcook.data.local.repository

import com.example.freshcook.data.local.db.MealPlanDao
import com.example.freshcook.data.local.mapper.toDomain
import com.example.freshcook.data.local.mapper.toEntity
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.repository.MealPlanRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomMealPlanRepository
    @Inject
    constructor(
        private val dao: MealPlanDao,
    ) : MealPlanRepository {
        override fun observeSelections(): Flow<List<MealPlanSelection>> = dao.observe().map { list -> list.map { it.toDomain() } }

        override suspend fun getSelections(): List<MealPlanSelection> = dao.getAll().map { it.toDomain() }

        override suspend fun saveSelection(selection: MealPlanSelection): DomainResult<Unit> =
            writeSafely {
                if (selection.recipeId.isBlank() || selection.portions !in 1..99) {
                    return@writeSafely DomainResult.Failure(DomainError.InvalidInput("selection", "Некорректные порции или рецепт"))
                }
                dao.upsert(selection.toEntity())
                DomainResult.Success(Unit)
            }

        override suspend fun setPortions(
            recipeId: String,
            portions: Int,
        ): DomainResult<Unit> =
            writeSafely {
                if (portions !in 1..99) return@writeSafely DomainResult.Failure(DomainError.InvalidInput("portions", "От 1 до 99"))
                if (dao.setPortions(recipeId, portions) == 0) {
                    DomainResult.Failure(DomainError.NotFound("Selection", recipeId))
                } else {
                    DomainResult.Success(Unit)
                }
            }

        override suspend fun removeSelection(recipeId: String): DomainResult<Unit> =
            writeSafely {
                if (dao.delete(recipeId) == 0) {
                    DomainResult.Failure(DomainError.NotFound("Selection", recipeId))
                } else {
                    DomainResult.Success(Unit)
                }
            }
    }
