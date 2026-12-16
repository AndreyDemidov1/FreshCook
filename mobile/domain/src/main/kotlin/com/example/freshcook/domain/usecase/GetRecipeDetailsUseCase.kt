package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.repository.RecipeRepository

/** Loads recipe details and reports a missing recipe as a domain failure. */
class GetRecipeDetailsUseCase(
    private val repository: RecipeRepository,
) {
    /** Loads recipe details and reports a missing recipe as a domain failure. */
    suspend operator fun invoke(recipeId: String): DomainResult<Recipe> {
        if (recipeId.isBlank()) return DomainResult.Failure(DomainError.InvalidInput("recipeId", "ID рецепта не указан"))
        return when (val result = repository.getDetails(recipeId)) {
            is DomainResult.Failure -> {
                result
            }

            is DomainResult.Success -> {
                result.value?.let { DomainResult.Success(it) }
                    ?: DomainResult.Failure(DomainError.NotFound("Recipe", recipeId))
            }
        }
    }
}
