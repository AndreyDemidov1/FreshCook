package com.example.freshcook.data.local.repository

import com.example.freshcook.data.local.db.MealPlanDao
import com.example.freshcook.data.local.db.RecipeDao
import com.example.freshcook.data.local.mapper.toDomain
import com.example.freshcook.data.local.mapper.toEntity
import com.example.freshcook.data.local.mapper.toSearchCache
import com.example.freshcook.data.local.mapper.toSummaries
import com.example.freshcook.data.remote.RemoteCatalogDataSource
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.CatalogRecipeSummary
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.repository.RecipeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import javax.inject.Inject

/** Room-backed implementation of the recipe repository contract. */
class RoomRecipeRepository
    @Inject
    constructor(
        private val dao: RecipeDao,
        private val remote: RemoteCatalogDataSource,
        private val json: Json,
        private val plans: MealPlanDao,
    ) : RecipeRepository {
        /** Searches the recipe catalog using the supplied query. */
        override suspend fun searchRecipes(query: String): DomainResult<List<CatalogRecipeSummary>> {
            val key = query.trim().lowercase()
            if (key.isEmpty()) return DomainResult.Failure(DomainError.InvalidInput("query", "Введите название блюда"))
            val result = remote.searchRecipes(query.trim())
            return when (result) {
                is DomainResult.Success -> {
                    when (
                        val cache =
                            writeSafely {
                                dao.saveSearchCache(result.value.toSearchCache(key, System.currentTimeMillis(), json))
                                DomainResult.Success(Unit)
                            }
                    ) {
                        is DomainResult.Failure -> cache
                        is DomainResult.Success -> result
                    }
                }

                is DomainResult.Failure -> {
                    if (result.error == DomainError.Offline || result.error == DomainError.RequestTimeout ||
                        result.error is DomainError.ExternalFailure
                    ) {
                        val cached = dao.searchCache(key)?.toSummaries(json)
                        if (cached != null) return DomainResult.Success(cached)
                    }
                    result
                }
            }
        }

        /** Loads recipe details for the specified identifier. */
        override suspend fun getDetails(recipeId: String): DomainResult<Recipe?> {
            // Cached recipe is the local source of truth; offline works without any network check.
            dao.getById(recipeId)?.let { return DomainResult.Success(it.toDomain(json)) }
            return when (val result = remote.recipeDetails(recipeId)) {
                is DomainResult.Success -> {
                    when (val saved = cacheViewed(result.value)) {
                        is DomainResult.Failure -> saved
                        is DomainResult.Success -> DomainResult.Success(result.value)
                    }
                }

                is DomainResult.Failure -> {
                    if (result.error is DomainError.NotFound) DomainResult.Success(null) else result
                }
            }
        }

        /** Loads recipe candidates for recommendation calculations. */
        override suspend fun getRecommendationCandidates(): DomainResult<List<Recipe>> =
            try {
                DomainResult.Success(dao.getAll().map { it.toDomain(json) })
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                DomainResult.Failure(DomainError.StorageFailure(error.message ?: "Не удалось прочитать рецепты"))
            }

        /** Caches recipe data for later use. */
        override suspend fun cacheViewed(recipe: Recipe): DomainResult<Unit> =
            writeSafely {
                if (recipe.id.isBlank() || recipe.baseServings <= 0) {
                    return@writeSafely DomainResult.Failure(DomainError.InvalidInput("recipe", "Некорректный рецепт"))
                }
                dao.upsert(recipe.toEntity(json))
                DomainResult.Success(Unit)
            }

        /** Deletes a personal recipe by identifier. */
        override suspend fun deletePersonal(recipeId: String): DomainResult<Unit> =
            writeSafely {
                if (!recipeId.startsWith("personal:")) {
                    return@writeSafely DomainResult.Failure(
                        DomainError.InvalidInput("recipeId", "Можно удалить только свой рецепт"),
                    )
                }
                if (plans.get(recipeId) != null) {
                    return@writeSafely DomainResult.Failure(
                        DomainError.Conflict("Сначала убери рецепт из плана приготовления"),
                    )
                }
                if (dao.deletePersonal(recipeId) == 0) {
                    DomainResult.Failure(DomainError.NotFound("Recipe", recipeId))
                } else {
                    DomainResult.Success(Unit)
                }
            }
    }
