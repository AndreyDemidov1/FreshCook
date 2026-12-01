package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.repository.MealPlanRepository
import kotlinx.coroutines.flow.Flow

class ObserveMealPlanUseCase(
    private val repository: MealPlanRepository,
) {
    operator fun invoke(): Flow<List<MealPlanSelection>> = repository.observeSelections()
}

class GetPlannedPortionsUseCase(
    private val repository: MealPlanRepository,
) {
    suspend operator fun invoke(recipeId: String): Int? = repository.getSelections().firstOrNull { it.recipeId == recipeId }?.portions
}

class RemoveFromMealPlanUseCase(
    private val repository: MealPlanRepository,
) {
    suspend operator fun invoke(id: String): DomainResult<Unit> = repository.removeSelection(id)
}
