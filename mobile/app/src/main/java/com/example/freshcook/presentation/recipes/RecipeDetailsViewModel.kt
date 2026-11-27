package com.example.freshcook.presentation.recipes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.usecase.GenerateShoppingListUseCase
import com.example.freshcook.domain.usecase.GetRecipeDetailsUseCase
import com.example.freshcook.domain.usecase.SelectRecipeUseCase
import com.example.freshcook.presentation.common.userMessage
import com.example.freshcook.presentation.navigation.RecipeDetailsRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface RecipeDetailsUiState {
    data object Loading : RecipeDetailsUiState

    data class Content(
        val recipe: Recipe,
        val portions: Int,
        val saving: Boolean = false,
    ) : RecipeDetailsUiState

    data class Error(
        val message: String,
    ) : RecipeDetailsUiState
}

@HiltViewModel
class RecipeDetailsViewModel
    @Inject
    constructor(
        private val savedStateHandle: SavedStateHandle,
        private val details: GetRecipeDetailsUseCase,
        private val selectRecipe: SelectRecipeUseCase,
        private val generateShopping: GenerateShoppingListUseCase,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow<RecipeDetailsUiState>(RecipeDetailsUiState.Loading)
        val uiState: StateFlow<RecipeDetailsUiState> = mutableState
        private val mutableMessages = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val messages = mutableMessages.asSharedFlow()

        private val recipeId: String = savedStateHandle.toRoute<RecipeDetailsRoute>().recipeId

        init {
            reload()
        }

        fun reload() {
            viewModelScope.launch {
                mutableState.value = RecipeDetailsUiState.Loading
                try {
                    when (val result = details(recipeId)) {
                        is DomainResult.Success -> {
                            mutableState.value =
                                RecipeDetailsUiState.Content(
                                    recipe = result.value,
                                    portions = result.value.baseServings.coerceIn(1, 99),
                                )
                        }

                        is DomainResult.Failure -> {
                            mutableState.value = RecipeDetailsUiState.Error(result.error.userMessage())
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    mutableState.value = RecipeDetailsUiState.Error("Не удалось загрузить рецепт")
                }
            }
        }

        fun changePortions(portions: Int) {
            mutableState.update { current ->
                if (current is RecipeDetailsUiState.Content && !current.saving) {
                    current.copy(portions = portions.coerceIn(1, 99))
                } else {
                    current
                }
            }
        }

        fun addToPlan() {
            val current = mutableState.value as? RecipeDetailsUiState.Content ?: return
            if (current.saving) return
            viewModelScope.launch {
                mutableState.value = current.copy(saving = true)
                try {
                    when (val selected = selectRecipe(current.recipe.id, current.portions)) {
                        is DomainResult.Failure -> {
                            mutableState.value = current.copy(saving = false)
                            mutableMessages.emit(selected.error.userMessage())
                        }

                        is DomainResult.Success -> {
                            // Обновление списка не удаляет ручные позиции и может запросить уточнение единиц.
                            val notice =
                                when (val generated = generateShopping()) {
                                    is DomainResult.Success -> {
                                        "Рецепт добавлен в план. Список покупок обновлён."
                                    }

                                    is DomainResult.Failure -> {
                                        "Рецепт добавлен, но покупки ещё не рассчитаны: ${generated.error.userMessage()}"
                                    }
                                }
                            mutableState.value = current.copy(saving = false)
                            mutableMessages.emit(notice)
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    mutableState.value = current.copy(saving = false)
                    mutableMessages.emit("Ошибка сохранения плана. Проверь данные и повтори.")
                }
            }
        }
    }
