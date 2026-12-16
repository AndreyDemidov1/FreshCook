package com.example.freshcook.presentation.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.usecase.GenerateShoppingListUseCase
import com.example.freshcook.domain.usecase.GetRecipeDetailsUseCase
import com.example.freshcook.domain.usecase.ObserveMealPlanUseCase
import com.example.freshcook.domain.usecase.RemoveFromMealPlanUseCase
import com.example.freshcook.presentation.common.userMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Recipe information and selected portions displayed in the meal plan. */
data class PlannedRecipe(
    val selection: MealPlanSelection,
    val recipe: Recipe?,
)

/** Manages meal plan UI state and delegates operations to domain use cases. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MealPlanViewModel
    @Inject
    constructor(
        observe: ObserveMealPlanUseCase,
        private val details: GetRecipeDetailsUseCase,
        private val remove: RemoveFromMealPlanUseCase,
        private val generate: GenerateShoppingListUseCase,
    ) : ViewModel() {
        private val notifications = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val messages = notifications.asSharedFlow()
        val items: StateFlow<List<PlannedRecipe>> =
            observe()
                .mapLatest { selected ->
                    selected.map { selection ->
                        val recipe =
                            when (val result = details(selection.recipeId)) {
                                is DomainResult.Success -> result.value
                                is DomainResult.Failure -> null
                            }
                        PlannedRecipe(selection, recipe)
                    }
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

        /** Removes the selected recipe from the meal plan. */
        fun removeRecipe(id: String) {
            viewModelScope.launch {
                when (val result = remove(id)) {
                    is DomainResult.Failure -> {
                        notifications.emit(result.error.userMessage())
                    }

                    is DomainResult.Success -> {
                        when (val shopping = generate()) {
                            is DomainResult.Failure -> {
                                notifications.emit(
                                    "Рецепт удалён, но список покупок не пересчитан: ${shopping.error.userMessage()}",
                                )
                            }

                            is DomainResult.Success -> {
                                notifications.emit("Рецепт удалён из плана")
                            }
                        }
                    }
                }
            }
        }
    }
