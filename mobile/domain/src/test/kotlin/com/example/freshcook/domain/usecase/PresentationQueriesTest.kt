package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.model.ShoppingItem
import com.example.freshcook.domain.model.ShoppingSource
import com.example.freshcook.domain.testutil.FakeRecipeRepository
import com.example.freshcook.domain.testutil.FakeShoppingRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

/** Regression tests for presentation queries. */
class PresentationQueriesTest {
    /** Test case: saved recipes are read from local repository. */
    @Test
    fun savedRecipesAreReadFromLocalRepository() =
        runBlocking {
            val repository = FakeRecipeRepository()
            repository.recipes["recipe-1"] = Recipe("recipe-1", "Омлет", 2, emptyList(), listOf("Шаг 1"))

            val result = GetSavedRecipesUseCase(repository)()

            assertTrue(result is DomainResult.Success)
            assertEquals("Омлет", (result as DomainResult.Success).value.single().title)
        }

    /** Test case: saved recipes propagate storage failures. */
    @Test
    fun savedRecipesPropagateStorageFailures() =
        runBlocking {
            val repository = FakeRecipeRepository()
            repository.candidatesResult = DomainResult.Failure(DomainError.StorageFailure("DB unavailable"))

            val result = GetSavedRecipesUseCase(repository)()

            assertTrue(result is DomainResult.Failure)
            assertTrue((result as DomainResult.Failure).error is DomainError.StorageFailure)
        }

    /** Test case: shopping items are read through domain contract. */
    @Test
    fun shoppingItemsAreReadThroughDomainContract() =
        runBlocking {
            val repository = FakeShoppingRepository()
            repository.items +=
                ShoppingItem(
                    "milk",
                    "Молоко",
                    BigDecimal.ONE,
                    MeasurementUnit.LITER,
                    ShoppingSource.MANUAL,
                )

            val items = ObserveShoppingItemsUseCase(repository)().first()

            assertEquals(1, items.size)
            assertEquals(ShoppingSource.MANUAL, items.single().source)
        }

    /** Test case: generated shopping can be checked without changing manual items. */
    @Test
    fun generatedShoppingCanBeCheckedWithoutChangingManualItems() =
        runBlocking {
            val repository = FakeShoppingRepository()
            repository.items +=
                ShoppingItem(
                    "generated",
                    "Соль",
                    BigDecimal("20"),
                    MeasurementUnit.GRAM,
                    ShoppingSource.GENERATED,
                )
            repository.items +=
                ShoppingItem(
                    "manual",
                    "Молоко",
                    BigDecimal.ONE,
                    MeasurementUnit.LITER,
                    ShoppingSource.MANUAL,
                )

            val result = SetShoppingItemCheckedUseCase(repository)("generated", true)

            assertTrue(result is DomainResult.Success)
            assertTrue(repository.items.first { it.id == "generated" }.checked)
            assertTrue(!repository.items.first { it.id == "manual" }.checked)
        }

    /** Test case: shopping check refuses unknown id. */
    @Test
    fun shoppingCheckRefusesUnknownId() =
        runBlocking {
            val result = SetShoppingItemCheckedUseCase(FakeShoppingRepository())("missing", true)
            assertTrue(result is DomainResult.Failure)
            assertTrue((result as DomainResult.Failure).error is DomainError.NotFound)
        }
}
