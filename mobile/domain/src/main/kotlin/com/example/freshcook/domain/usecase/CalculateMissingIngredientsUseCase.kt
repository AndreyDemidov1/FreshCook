package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MissingIngredientsReport
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.repository.MealPlanRepository
import com.example.freshcook.domain.repository.StockRepository
import java.time.Clock
import java.time.LocalDate

/** Calculates ingredient deficits across the meal plan using available stock. */
class CalculateMissingIngredientsUseCase(
    private val mealPlan: MealPlanRepository,
    private val details: GetRecipeDetailsUseCase,
    private val stock: StockRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) {
    /** Calculates ingredient deficits across the meal plan using available stock. */
    suspend operator fun invoke(): DomainResult<MissingIngredientsReport> {
        val selections = mealPlan.getSelections()
        val recipes = mutableMapOf<String, Recipe>()
        for (selection in selections) {
            when (val result = details(selection.recipeId)) {
                is DomainResult.Failure -> return result
                is DomainResult.Success -> recipes[selection.recipeId] = result.value
            }
        }
        return MissingIngredientsCalculator.calculate(selections, recipes, stock.getEntries(), LocalDate.now(clock))
    }
}
