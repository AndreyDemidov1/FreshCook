package com.example.freshcook.data.remote

import com.example.freshcook.data.mapper.toDomain
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.CatalogRecipeSummary
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.Recipe
import java.util.UUID
import javax.inject.Inject

/** Вызовы внешнего API каталога. */
class RemoteCatalogDataSource
    @Inject
    constructor(
        private val api: CatalogApi,
        private val executor: RemoteCallExecutor,
    ) {
        /** Looks up product information by GTIN. */
        suspend fun findProduct(gtin: String): DomainResult<Product> {
            if (!gtin.matches(Regex("[0-9]{8,14}"))) {
                return DomainResult.Failure(DomainError.InvalidInput("gtin", "Введите 8–14 цифр"))
            }
            // ID создаётся один раз на результат удалённого поиска; сохранением управляет репозиторий.
            return executor.execute(request = { api.findProduct(gtin) }, convert = { dto ->
                dto.toDomain(localId = UUID.randomUUID().toString())
            })
        }

        /** Searches the recipe catalog using the supplied query. */
        suspend fun searchRecipes(query: String): DomainResult<List<CatalogRecipeSummary>> {
            val normalized = query.trim()
            if (normalized.isEmpty() || normalized.length > 100) {
                return DomainResult.Failure(DomainError.InvalidInput("query", "Запрос: от 1 до 100 символов"))
            }
            return executor.execute({ api.searchRecipes(normalized) }) { it.items.map { dto -> dto.toDomain() } }
        }

        /** Loads details for the specified recipe. */
        suspend fun recipeDetails(id: String): DomainResult<Recipe> {
            if (!id.matches(Regex("[0-9]{1,20}"))) {
                return DomainResult.Failure(DomainError.InvalidInput("id", "Некорректный идентификатор рецепта"))
            }
            return executor.execute({ api.recipeDetails(id) }) { it.toDomain() }
        }

        /** Searches recipes using an ingredient as the query. */
        suspend fun recipesByIngredient(ingredient: String): DomainResult<List<CatalogRecipeSummary>> {
            val normalized = ingredient.trim()
            if (!normalized.matches(Regex("""[\p{L}\p{N} _-]{1,80}"""))) {
                return DomainResult.Failure(
                    DomainError.InvalidInput(
                        "ingredient",
                        "Название ингредиента: от 1 до 80 символов (буквы, цифры, пробел, _ или -)",
                    ),
                )
            }
            return executor.execute({ api.recipesByIngredient(normalized) }) { it.items.map { dto -> dto.toDomain() } }
        }
    }
