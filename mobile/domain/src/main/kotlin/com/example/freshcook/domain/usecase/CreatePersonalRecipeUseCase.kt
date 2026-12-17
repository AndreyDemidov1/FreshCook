package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.model.RecipeIngredient
import com.example.freshcook.domain.model.UnitFamily
import com.example.freshcook.domain.repository.RecipeRepository
import java.util.UUID

/** Input values for one ingredient of a personal recipe. */
data class PersonalRecipeIngredientInput(
    val name: String,
    val quantity: String,
    val unit: MeasurementUnit,
)

/** Input values required to create or edit a personal recipe. */
data class PersonalRecipeInput(
    val title: String,
    val servings: String,
    val ingredients: List<PersonalRecipeIngredientInput>,
    val steps: List<String>,
    val imageUri: String? = null,
    val recipeId: String? = null,
)

/** Проверка пользовательского рецепта живёт в Domain, сохранение — в репозитории. */
class CreatePersonalRecipeUseCase(
    private val recipes: RecipeRepository,
) {
    /** Validates recipe input and persists a personal recipe. */
    suspend operator fun invoke(input: PersonalRecipeInput): DomainResult<Recipe> {
        val title = input.title.trim()
        if (title.length !in 2..120) {
            return DomainResult.Failure(DomainError.InvalidInput("title", "Укажи название (2–120 символов)"))
        }
        val servings = input.servings.toIntOrNull()
        if (servings == null || servings !in 1..100) {
            return DomainResult.Failure(DomainError.InvalidInput("servings", "Количество порций: от 1 до 100"))
        }
        if (input.ingredients.isEmpty()) {
            return DomainResult.Failure(DomainError.InvalidInput("ingredients", "Добавь хотя бы один ингредиент"))
        }
        val ingredients =
            input.ingredients.mapIndexed { index, item ->
                val name = item.name.trim()
                if (name.length !in 1..120) {
                    return DomainResult.Failure(DomainError.InvalidInput("ingredients", "Укажи название ингредиента №${index + 1}"))
                }
                val amount =
                    item.quantity
                        .trim()
                        .replace(',', '.')
                        .toBigDecimalOrNull()
                if (amount == null || amount.signum() <= 0 || amount.precision() > 12 || amount.scale() > 3) {
                    return DomainResult.Failure(
                        DomainError.InvalidInput("ingredients", "Количество ингредиента №${index + 1} должно быть положительным"),
                    )
                }
                if (item.unit.family == UnitFamily.UNRESOLVED) {
                    return DomainResult.Failure(DomainError.InvalidInput("ingredients", "Уточни единицу ингредиента №${index + 1}"))
                }
                RecipeIngredient(name = name, quantity = amount, unit = item.unit)
            }
        val steps = input.steps.map { it.trim() }
        if (steps.isEmpty() || steps.any { it.isBlank() }) {
            return DomainResult.Failure(DomainError.InvalidInput("steps", "Заполни все шаги приготовления"))
        }
        if (steps.size > 30) {
            return DomainResult.Failure(DomainError.InvalidInput("steps", "Не более 30 шагов"))
        }
        if (input.recipeId != null && !input.recipeId.startsWith("personal:")) {
            return DomainResult.Failure(DomainError.InvalidInput("recipeId", "Можно изменять только свои рецепты"))
        }
        val recipe =
            Recipe(
                id = input.recipeId ?: "personal:${UUID.randomUUID()}",
                title = title,
                baseServings = servings,
                ingredients = ingredients,
                steps = steps,
                imageUrl = input.imageUri?.takeIf { it.isNotBlank() },
            )
        return when (val saved = recipes.cacheViewed(recipe)) {
            is DomainResult.Success -> DomainResult.Success(recipe)
            is DomainResult.Failure -> saved
        }
    }
}
