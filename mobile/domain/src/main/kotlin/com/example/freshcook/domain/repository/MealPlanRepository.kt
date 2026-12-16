package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MealPlanSelection
import kotlinx.coroutines.flow.Flow

/** Domain contract for observing and updating recipe selections in the meal plan. */
interface MealPlanRepository {
    /** Observes changes to the meal plan selections. */
    fun observeSelections(): Flow<List<MealPlanSelection>>

    /** Reads the current meal plan selections. */
    suspend fun getSelections(): List<MealPlanSelection>

    /** Повторный выбор того же рецепта обновляет порции, не дублирует запись. */
    suspend fun saveSelection(selection: MealPlanSelection): DomainResult<Unit>

    /** Updates the portion count for the selected recipe. */
    suspend fun setPortions(
        recipeId: String,
        portions: Int,
    ): DomainResult<Unit>

    /** Removes a recipe selection from the meal plan. */
    suspend fun removeSelection(recipeId: String): DomainResult<Unit>
}
