package com.example.freshcook.domain.model

/** Краткий рецепт из внешнего каталога. Не содержит выдуманных ингредиентов или порций. */
data class CatalogRecipeSummary(
    val id: String,
    val title: String,
    val imageUrl: String? = null,
)
