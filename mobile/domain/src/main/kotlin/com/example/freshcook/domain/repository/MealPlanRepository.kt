package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MealPlanSelection
import kotlinx.coroutines.flow.Flow

interface MealPlanRepository {
    fun observeSelections(): Flow<List<MealPlanSelection>>

    suspend fun getSelections(): List<MealPlanSelection>

    /** Повторный выбор того же рецепта обновляет порции, не дублирует запись. */
    suspend fun saveSelection(selection: MealPlanSelection): DomainResult<Unit>

    suspend fun setPortions(
        recipeId: String,
        portions: Int,
    ): DomainResult<Unit>

    suspend fun removeSelection(recipeId: String): DomainResult<Unit>
}
