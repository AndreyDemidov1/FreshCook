package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.MissingIngredient
import com.example.freshcook.domain.model.MissingIngredientsReport
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.model.UnitFamily
import java.math.BigDecimal
import java.math.MathContext
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Чистая (без I/O) арифметика общего плана; используется и рекомендациями. */
internal object MissingIngredientsCalculator {
    /** Aggregated ingredient requirement expressed in a base unit. */
    private data class Demand(
        val key: String,
        val name: String,
        val productId: String?,
        val family: UnitFamily,
        val quantity: BigDecimal,
    )

    /** Aggregates ingredient demand across selected recipes and subtracts usable stock. */
    fun calculate(
        selections: List<MealPlanSelection>,
        recipes: Map<String, Recipe>,
        stock: List<StockEntry>,
        today: LocalDate,
    ): DomainResult<MissingIngredientsReport> {
        val seen = mutableSetOf<String>()
        val demands = linkedMapOf<String, Demand>()
        val stockByName = stock.groupBy { normalize(it.product.name) }
        val stockById = stock.groupBy { it.product.id }
        for (selection in selections) {
            if (selection.portions <= 0) {
                return DomainResult.Failure(
                    DomainError.InvalidInput("portions", "Количество порций должно быть положительным"),
                )
            }
            if (!seen.add(selection.recipeId)) {
                return DomainResult.Failure(DomainError.Conflict("Рецепт выбран дважды: ${selection.recipeId}"))
            }
            val recipe =
                recipes[selection.recipeId]
                    ?: return DomainResult.Failure(DomainError.NotFound("Recipe", selection.recipeId))
            if (recipe.baseServings <= 0) {
                return DomainResult.Failure(
                    DomainError.InvalidInput("baseServings", "Некорректное число порций у ${recipe.title}"),
                )
            }
            for (ingredient in recipe.ingredients) {
                val name = ingredient.name.trim()
                if (name.isBlank()) {
                    return DomainResult.Failure(
                        DomainError.InvalidInput("ingredient", "Пустое название ингредиента"),
                    )
                }
                val amount = ingredient.quantity
                if (amount == null) {
                    return DomainResult.Failure(
                        DomainError.ClarificationRequired(name, "В рецепте не указано количество"),
                    )
                }
                if (amount.signum() <= 0) {
                    return DomainResult.Failure(
                        DomainError.InvalidInput("quantity", "Количество ингредиента $name должно быть больше нуля"),
                    )
                }
                if (ingredient.unit.family == UnitFamily.UNRESOLVED) {
                    return DomainResult.Failure(
                        DomainError.ClarificationRequired(name, "Единица ${ingredient.unit} требует уточнения"),
                    )
                }
                val matchingProducts = stockByName[normalize(name)].orEmpty().map { it.product.id }.distinct()
                val id =
                    ingredient.productId ?: when (matchingProducts.size) {
                        0 -> null

                        1 -> matchingProducts.first()

                        else -> return DomainResult.Failure(
                            DomainError.ClarificationRequired(name, "Несколько товаров совпадают по названию"),
                        )
                    }
                val key = id?.let { "product:$it" } ?: "name:${normalize(name)}"
                val scaled =
                    ingredient.unit
                        .toBase(amount)
                        .multiply(BigDecimal(selection.portions))
                        .divide(BigDecimal(recipe.baseServings), MathContext.DECIMAL128)
                val prev = demands[key]
                if (prev != null && prev.family != ingredient.unit.family) {
                    return DomainResult.Failure(
                        DomainError.ClarificationRequired(name, "Несовместимые единицы разных рецептов"),
                    )
                }
                demands[key] =
                    Demand(
                        key = key,
                        name = prev?.name ?: name,
                        productId = id,
                        family = ingredient.unit.family,
                        quantity = (prev?.quantity ?: BigDecimal.ZERO).add(scaled),
                    )
            }
        }
        val missing = mutableListOf<MissingIngredient>()
        for (demand in demands.values) {
            val available =
                (
                    if (demand.productId != null) {
                        stockById[demand.productId].orEmpty()
                    } else {
                        stockByName[normalize(demand.name)].orEmpty()
                    }
                ).filter { it.batch.isUsable(today) }
                    .distinctBy { it.batch.id }
            if (available.any { it.batch.unit.family != demand.family }) {
                return DomainResult.Failure(
                    DomainError.ClarificationRequired(demand.name, "Единицы партии и рецепта несовместимы"),
                )
            }
            val onHand =
                available.fold(BigDecimal.ZERO) { sum, entry ->
                    sum + entry.batch.unit.toBase(entry.batch.quantity)
                }
            val deficit = demand.quantity.subtract(onHand)
            if (deficit.signum() > 0) {
                missing +=
                    MissingIngredient(
                        name = demand.name,
                        quantity = deficit.stripTrailingZeros(),
                        unit = requireNotNull(MeasurementUnit.baseOf(demand.family)),
                        productId = demand.productId,
                    )
            }
        }
        return DomainResult.Success(MissingIngredientsReport(missing))
    }

    /** Finds the nearest expiry interval among stock relevant to the recipe. */
    fun nearestExpiryDays(
        recipe: Recipe,
        stock: List<StockEntry>,
        today: LocalDate,
    ): Long? {
        val names = recipe.ingredients.map { normalize(it.name) }.toSet()
        val ids = recipe.ingredients.mapNotNull { it.productId }.toSet()
        return stock
            .asSequence()
            .filter { it.batch.isUsable(today) && (it.product.id in ids || normalize(it.product.name) in names) }
            .mapNotNull { it.batch.expiryDate?.let { date -> ChronoUnit.DAYS.between(today, date) } }
            .minOrNull()
    }

    private fun normalize(value: String): String = value.trim().lowercase().replace(Regex("\\s+"), " ")
}
