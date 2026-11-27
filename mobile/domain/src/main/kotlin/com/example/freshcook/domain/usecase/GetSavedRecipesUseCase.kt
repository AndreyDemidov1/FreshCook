package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.repository.RecipeRepository

/** Полные рецепты, уже сохранённые в Room; доступны без сети и без авторизации. */
class GetSavedRecipesUseCase(
    private val repository: RecipeRepository,
) {
    suspend operator fun invoke(): DomainResult<List<Recipe>> = repository.getRecommendationCandidates()
}
