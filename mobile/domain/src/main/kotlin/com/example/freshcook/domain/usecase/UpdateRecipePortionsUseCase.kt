package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.repository.MealPlanRepository

/** Смена порций запускает обновление GENERATED-покупок, но НЕ списывает партии. */
class UpdateRecipePortionsUseCase(
    private val plan: MealPlanRepository,
    private val shoppingList: GenerateShoppingListUseCase,
) {
    /** Updates the number of portions for a selected recipe in the meal plan. */
    suspend operator fun invoke(
        recipeId: String,
        portions: Int,
    ): DomainResult<Unit> {
        if (portions !in 1..99) return DomainResult.Failure(DomainError.InvalidInput("portions", "Допустимо от 1 до 99 порций"))
        if (plan.getSelections().none { it.recipeId == recipeId }) {
            return DomainResult.Failure(DomainError.NotFound("MealPlanSelection", recipeId))
        }
        when (val updated = plan.setPortions(recipeId, portions)) {
            is DomainResult.Failure -> return updated
            is DomainResult.Success -> Unit
        }
        return when (val refreshed = shoppingList()) {
            is DomainResult.Failure -> refreshed
            is DomainResult.Success -> DomainResult.Success(Unit)
        }
    }
}
