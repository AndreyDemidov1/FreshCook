package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.CatalogRecipeSummary
import com.example.freshcook.domain.model.Recipe

/** Domain contract for recipe search, details, caching and personal recipes. */
interface RecipeRepository {
    /** Searches the recipe catalog using the supplied query. */
    suspend fun searchRecipes(query: String): DomainResult<List<CatalogRecipeSummary>>

    /** Loads recipe details for the specified identifier. */
    suspend fun getDetails(recipeId: String): DomainResult<Recipe?>

    /** Loads recipe candidates for recommendation calculations. */
    suspend fun getRecommendationCandidates(): DomainResult<List<Recipe>>

    /** Should: сохраняет просмотренный рецепт для офлайн-режима. */
    suspend fun cacheViewed(recipe: Recipe): DomainResult<Unit>

    /** Удаление разрешено только для пользовательского рецепта. */
    suspend fun deletePersonal(recipeId: String): DomainResult<Unit>
}
