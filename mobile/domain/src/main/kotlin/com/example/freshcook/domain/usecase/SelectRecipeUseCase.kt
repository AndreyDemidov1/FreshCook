package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.repository.MealPlanRepository

class SelectRecipeUseCase(
    private val plan: MealPlanRepository,
    private val details: GetRecipeDetailsUseCase,
) {
    suspend operator fun invoke(
        recipeId: String,
        portions: Int,
    ): DomainResult<Unit> {
        if (portions !in 1..99) return DomainResult.Failure(DomainError.InvalidInput("portions", "Допустимо от 1 до 99 порций"))
        when (val recipe = details(recipeId)) {
            is DomainResult.Failure -> {
                return recipe
            }

            is DomainResult.Success -> {
                if (recipe.value.baseServings <= 0) {
                    return DomainResult.Failure(DomainError.InvalidInput("baseServings", "Некорректный рецепт"))
                }
            }
        }
        return plan.saveSelection(MealPlanSelection(recipeId, portions))
    }
}
