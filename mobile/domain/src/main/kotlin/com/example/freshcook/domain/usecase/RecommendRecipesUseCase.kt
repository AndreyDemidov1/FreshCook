package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.model.RecipeRecommendation
import com.example.freshcook.domain.model.RecipeRecommendations
import com.example.freshcook.domain.repository.RecipeRepository
import com.example.freshcook.domain.repository.StockRepository
import java.time.Clock
import java.time.LocalDate

/** Builds recipe recommendations using the available ingredients and stock information. */
class RecommendRecipesUseCase(
    private val recipes: RecipeRepository,
    private val stock: StockRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) {
    /** Builds recipe recommendations using the available ingredients and stock information. */
    suspend operator fun invoke(): DomainResult<RecipeRecommendations> {
        val candidates =
            when (val result = recipes.getRecommendationCandidates()) {
                is DomainResult.Failure -> return result
                is DomainResult.Success -> result.value
            }
        val entries = stock.getEntries()
        val today = LocalDate.now(clock)
        val ready = mutableListOf<RecipeRecommendation>()
        val needs = mutableListOf<RecipeRecommendation>()
        for (recipe in candidates) {
            if (recipe.baseServings <=
                0
            ) {
                return DomainResult.Failure(DomainError.InvalidInput("baseServings", "Некорректный рецепт: ${recipe.id}"))
            }
            // Считаем каждое блюдо отдельно; рекомендации НЕ расходуют запас и НЕ меняют план.
            when (
                val calculation =
                    MissingIngredientsCalculator.calculate(
                        listOf(MealPlanSelection(recipe.id, recipe.baseServings)),
                        mapOf(recipe.id to recipe),
                        entries,
                        today,
                    )
            ) {
                is DomainResult.Failure -> {
                    return calculation
                }

                is DomainResult.Success -> {
                    val entry =
                        RecipeRecommendation(
                            recipe,
                            calculation.value.missing,
                            MissingIngredientsCalculator.nearestExpiryDays(recipe, entries, today),
                        )
                    if (entry.missing.isEmpty()) ready += entry else needs += entry
                }
            }
        }
        val order = compareBy<RecipeRecommendation> { it.nearestExpiryDays ?: Long.MAX_VALUE }.thenBy { it.recipe.title }
        return DomainResult.Success(RecipeRecommendations(ready.sortedWith(order), needs.sortedWith(order)))
    }
}
