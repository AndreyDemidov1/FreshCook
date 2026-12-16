package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.repository.RecipeRepository

/** Deletes a personal recipe through the repository. */
class DeletePersonalRecipeUseCase(
    private val repository: RecipeRepository,
) {
    /** Deletes a personal recipe through the repository. */
    suspend operator fun invoke(recipeId: String): DomainResult<Unit> {
        if (!recipeId.startsWith("personal:")) {
            return DomainResult.Failure(DomainError.InvalidInput("recipeId", "Каталожные рецепты удалять нельзя"))
        }
        return repository.deletePersonal(recipeId)
    }
}
