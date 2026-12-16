package com.example.freshcook.data.local

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.freshcook.data.local.db.FreshCookDatabase
import com.example.freshcook.data.local.repository.RoomRecipeRepository
import com.example.freshcook.data.remote.RemoteCatalogDataSource
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.CatalogRecipeSummary
import com.example.freshcook.domain.model.Recipe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Regression tests for room recipe offline instrumented. */
@RunWith(AndroidJUnit4::class)
class RoomRecipeOfflineInstrumentedTest {
    private lateinit var db: FreshCookDatabase
    private val remote = mockk<RemoteCatalogDataSource>()

    /** Initializes the room recipe offline instrumented test fixture. */
    @Before fun init() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db =
            Room
                .inMemoryDatabaseBuilder(context, FreshCookDatabase::class.java)
                .setDriver(BundledSQLiteDriver())
                .build()
    }

    /** Releases resources created for the test. */
    @After fun close() {
        db.close()
    }

    /** Test case: search returns cached results when network disappears. */
    @Test fun searchReturnsCachedResultsWhenNetworkDisappears() =
        runBlocking {
            val repo = RoomRecipeRepository(db.recipes(), remote, Json, db.mealPlan())
            val summaries = listOf(CatalogRecipeSummary("42", "Борщ"))
            coEvery { remote.searchRecipes("борщ") } returns DomainResult.Success(summaries)
            assertEquals(summaries, (repo.searchRecipes("борщ") as DomainResult.Success).value)
            coEvery { remote.searchRecipes("борщ") } returns DomainResult.Failure(DomainError.Offline)
            val offline = repo.searchRecipes("борщ")
            assertTrue(offline is DomainResult.Success)
            assertEquals(summaries, (offline as DomainResult.Success).value)
        }

    /** Test case: previously viewed recipe opens without network. */
    @Test fun previouslyViewedRecipeOpensWithoutNetwork() =
        runBlocking {
            val repo = RoomRecipeRepository(db.recipes(), remote, Json, db.mealPlan())
            val recipe = Recipe("42", "Борщ", 1, emptyList(), listOf("Приготовить"))
            coEvery { remote.recipeDetails("42") } returns DomainResult.Success(recipe)
            assertEquals(recipe, (repo.getDetails("42") as DomainResult.Success).value)
            // Никакого запроса больше не требуется, рецепт уже находится в Room.
            coEvery { remote.recipeDetails("42") } returns DomainResult.Failure(DomainError.Offline)
            assertEquals(recipe, (repo.getDetails("42") as DomainResult.Success).value)
        }
}
