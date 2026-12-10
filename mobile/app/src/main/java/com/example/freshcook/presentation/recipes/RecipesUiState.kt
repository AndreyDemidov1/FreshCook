package com.example.freshcook.presentation.recipes

import com.example.freshcook.domain.model.CatalogRecipeSummary
import com.example.freshcook.domain.model.Recipe

/** Каталог содержит только реальные ответы сервера и сохранённые в Room рецепты. */
data class RecipesUiState(
    val query: String = "",
    val loadingSaved: Boolean = true,
    val searching: Boolean = false,
    val searched: Boolean = false,
    val saved: List<Recipe> = emptyList(),
    val results: List<CatalogRecipeSummary> = emptyList(),
    val savedError: String? = null,
    val searchError: String? = null,
    val searchOffline: Boolean = false,
)
