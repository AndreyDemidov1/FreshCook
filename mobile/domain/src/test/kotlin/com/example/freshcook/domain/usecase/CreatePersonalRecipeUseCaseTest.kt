package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.testutil.FakeRecipeRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreatePersonalRecipeUseCaseTest {
    private val repository = FakeRecipeRepository()
    private val create = CreatePersonalRecipeUseCase(repository)

    private fun valid() =
        PersonalRecipeInput(
            title = "Салат",
            servings = "2",
            ingredients = listOf(PersonalRecipeIngredientInput("Помидоры", "250", MeasurementUnit.GRAM)),
            steps = listOf("Нарезать овощи", "Перемешать"),
        )

    @Test
    fun savesRecipeToRepository() =
        runBlocking {
            val result = create(valid())
            assertTrue(result is DomainResult.Success)
            val recipe = (result as DomainResult.Success).value
            assertTrue(recipe.id.startsWith("personal:"))
            assertEquals(2, recipe.baseServings)
            assertEquals(
                "250",
                recipe.ingredients
                    .single()
                    .quantity
                    ?.toPlainString(),
            )
            assertEquals(recipe, repository.cache[recipe.id])
        }

    @Test
    fun invalidQuantityDoesNotSave() =
        runBlocking {
            val result =
                create(
                    valid().copy(
                        ingredients = listOf(PersonalRecipeIngredientInput("Помидоры", "abc", MeasurementUnit.GRAM)),
                    ),
                )
            assertTrue(result is DomainResult.Failure)
            assertTrue((result as DomainResult.Failure).error is DomainError.InvalidInput)
            assertTrue(repository.cache.isEmpty())
        }

    @Test
    fun emptyStepsDoNotSave() =
        runBlocking {
            val result = create(valid().copy(steps = listOf("  ")))
            assertTrue(result is DomainResult.Failure)
            assertTrue(repository.cache.isEmpty())
        }

    @Test
    fun unresolvedUnitCannotBeUsedForCalculations() =
        runBlocking {
            val result =
                create(
                    valid().copy(
                        ingredients = listOf(PersonalRecipeIngredientInput("Помидоры", "2", MeasurementUnit.UNKNOWN)),
                    ),
                )
            assertTrue(result is DomainResult.Failure)
            assertTrue(repository.cache.isEmpty())
        }
}
