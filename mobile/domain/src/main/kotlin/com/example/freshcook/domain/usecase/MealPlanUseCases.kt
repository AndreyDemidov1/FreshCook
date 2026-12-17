package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.repository.MealPlanRepository
import kotlinx.coroutines.flow.Flow

/** Observes recipe selections and their portions in the meal plan. */
class ObserveMealPlanUseCase(
    private val repository: MealPlanRepository,
) {
    /** Observes recipe selections and their portions in the meal plan. */
    operator fun invoke(): Flow<List<MealPlanSelection>> = repository.observeSelections()
}

/** Reads the selected portion count for a recipe, if present. */
class GetPlannedPortionsUseCase(
    private val repository: MealPlanRepository,
) {
    /** Reads the selected portion count for a recipe, if present. */
    suspend operator fun invoke(recipeId: String): Int? = repository.getSelections().firstOrNull { it.recipeId == recipeId }?.portions
}

/** Removes a recipe selection from the meal plan. */
class RemoveFromMealPlanUseCase(
    private val repository: MealPlanRepository,
) {
    /** Removes a recipe selection from the meal plan. */
    suspend operator fun invoke(id: String): DomainResult<Unit> = repository.removeSelection(id)
}
