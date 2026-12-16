package com.example.freshcook.presentation.recipes

import androidx.lifecycle.ViewModelStore
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.CatalogRecipeSummary
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.repository.RecipeRepository
import com.example.freshcook.domain.usecase.GetSavedRecipesUseCase
import com.example.freshcook.domain.usecase.SearchRecipesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression tests for recipes view model. */
@OptIn(ExperimentalCoroutinesApi::class)
class RecipesViewModelTest {
    /** Test case: network failures stay visible and retry keeps saved recipes. */
    @Test fun networkFailuresStayVisibleAndRetryKeepsSavedRecipes() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val store = ViewModelStore()
            try {
                val repository = TestRecipeRepository()
                val vm = RecipesViewModel(GetSavedRecipesUseCase(repository), SearchRecipesUseCase(repository))
                store.put("recipes", vm)
                runCurrent()
                vm.onQueryChange("pasta")
                vm.search()
                runCurrent()
                assertFalse(vm.uiState.value.searching)
                assertFalse(vm.uiState.value.searched)
                assertTrue(
                    vm.uiState.value.searchError
                        .orEmpty()
                        .contains("Нет подключения"),
                )
                assertTrue(vm.uiState.value.searchOffline)
                assertEquals(1, vm.uiState.value.saved.size)
                repository.result = DomainResult.Failure(DomainError.ExternalFailure("Сервер временно недоступен"))
                vm.search()
                runCurrent()
                assertEquals("Сервер временно недоступен", vm.uiState.value.searchError)
                assertFalse(vm.uiState.value.searchOffline)
                repository.result = DomainResult.Success(listOf(CatalogRecipeSummary("1", "Pasta")))
                vm.search()
                runCurrent()
                assertNull(vm.uiState.value.searchError)
                assertFalse(vm.uiState.value.searchOffline)
                assertEquals(listOf("pasta", "pasta", "pasta"), repository.queries)
                assertTrue(vm.uiState.value.searched)
                assertEquals(1, vm.uiState.value.results.size)
                assertEquals(1, vm.uiState.value.saved.size)
            } finally {
                store.clear()
                Dispatchers.resetMain()
            }
        }

    /** Test case: editing query cancels old request and clears error. */
    @Test fun editingQueryCancelsOldRequestAndClearsError() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val store = ViewModelStore()
            try {
                val repository = TestRecipeRepository()
                val vm = RecipesViewModel(GetSavedRecipesUseCase(repository), SearchRecipesUseCase(repository))
                store.put("recipes", vm)
                runCurrent()
                vm.onQueryChange("old")
                vm.search()
                runCurrent()
                assertTrue(vm.uiState.value.searchError != null)
                vm.onQueryChange("slow")
                assertNull(vm.uiState.value.searchError)
                assertFalse(vm.uiState.value.searchOffline)
                repository.slow = true
                vm.search()
                runCurrent()
                assertTrue(vm.uiState.value.searching)
                vm.onQueryChange("new")
                repository.slow = false
                repository.result = DomainResult.Success(listOf(CatalogRecipeSummary("2", "New")))
                vm.search()
                runCurrent()
                assertFalse(vm.uiState.value.searching)
                assertEquals(
                    "New",
                    vm.uiState.value.results
                        .single()
                        .title,
                )
                assertNull(vm.uiState.value.searchError)
                assertFalse(vm.uiState.value.searchOffline)
            } finally {
                store.clear()
                Dispatchers.resetMain()
            }
        }

    /** Test recipe repository with configurable results and recorded search queries. */
    private class TestRecipeRepository : RecipeRepository {
        var result: DomainResult<List<CatalogRecipeSummary>> = DomainResult.Failure(DomainError.Offline)
        val queries = mutableListOf<String>()
        var slow = false

        /** Searches the recipe catalog using the supplied query. */
        override suspend fun searchRecipes(query: String): DomainResult<List<CatalogRecipeSummary>> {
            queries.add(query)
            if (slow) delay(10_000)
            return result
        }

        /** Loads recipe details for the specified identifier. */
        override suspend fun getDetails(recipeId: String): DomainResult<Recipe?> = DomainResult.Success(null)

        /** Loads recipe candidates for recommendation calculations. */
        override suspend fun getRecommendationCandidates(): DomainResult<List<Recipe>> =
            DomainResult.Success(listOf(Recipe("saved", "Saved", 1, emptyList(), emptyList())))

        /** Caches recipe data for later use. */
        override suspend fun cacheViewed(recipe: Recipe): DomainResult<Unit> = DomainResult.Success(Unit)

        /** Deletes a personal recipe by identifier. */
        override suspend fun deletePersonal(recipeId: String): DomainResult<Unit> = DomainResult.Success(Unit)
    }
}
