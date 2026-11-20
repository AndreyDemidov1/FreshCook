package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.CatalogRecipeSummary
import com.example.freshcook.domain.repository.RecipeRepository

class SearchRecipesUseCase(
    private val repository: RecipeRepository,
) {
    suspend operator fun invoke(query: String): DomainResult<List<CatalogRecipeSummary>> {
        val search = query.trim()
        if (search.isBlank()) return DomainResult.Failure(DomainError.InvalidInput("query", "Введите название блюда"))
        return repository.searchRecipes(search)
    }
}
