package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.repository.RecipeRepository

/** Should: хранит полный рецепт, но не гарантирует офлайн-фото без локально сохранённого файла. */
class CacheViewedRecipeUseCase(
    private val repository: RecipeRepository,
) {
    /** Caches a viewed recipe through the repository. */
    suspend operator fun invoke(recipe: Recipe): DomainResult<Unit> {
        if (recipe.id.isBlank() || recipe.title.isBlank() || recipe.baseServings <= 0) {
            return DomainResult.Failure(DomainError.InvalidInput("recipe", "Некорректные данные рецепта"))
        }
        return repository.cacheViewed(recipe)
    }
}
