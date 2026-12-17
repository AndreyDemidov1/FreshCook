package com.example.freshcook.presentation.recipes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.usecase.DeletePersonalRecipeUseCase
import com.example.freshcook.domain.usecase.GenerateShoppingListUseCase
import com.example.freshcook.domain.usecase.GetPlannedPortionsUseCase
import com.example.freshcook.domain.usecase.GetRecipeDetailsUseCase
import com.example.freshcook.domain.usecase.SelectRecipeUseCase
import com.example.freshcook.presentation.common.userMessage
import com.example.freshcook.presentation.navigation.RecipeDetailsRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** State model used to render recipe details. */
sealed interface RecipeDetailsUiState {
    /** Represents an in-progress request or initial load. */
    data object Loading : RecipeDetailsUiState

    /** Represents successfully loaded content. */
    data class Content(
        val recipe: Recipe,
        val portions: Int,
        val saving: Boolean = false,
        val savedPortions: Int? = null,
    ) : RecipeDetailsUiState

    /** Represents a failure that can be presented to the user. */
    data class Error(
        val message: String,
    ) : RecipeDetailsUiState
}

/** Manages recipe details UI state and delegates operations to domain use cases. */
@HiltViewModel
class RecipeDetailsViewModel
    @Inject
    constructor(
        private val savedStateHandle: SavedStateHandle,
        private val details: GetRecipeDetailsUseCase,
        private val getPlannedPortions: GetPlannedPortionsUseCase,
        private val selectRecipe: SelectRecipeUseCase,
        private val generateShopping: GenerateShoppingListUseCase,
        private val deletePersonal: DeletePersonalRecipeUseCase,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow<RecipeDetailsUiState>(RecipeDetailsUiState.Loading)
        val uiState: StateFlow<RecipeDetailsUiState> = mutableState
        private val mutableMessages = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val messages = mutableMessages.asSharedFlow()
        private val removedFlow = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        val removed = removedFlow.asSharedFlow()
        val deleting = MutableStateFlow(false)

        private val recipeId: String = savedStateHandle.toRoute<RecipeDetailsRoute>().recipeId

        private var reloadJob: Job? = null

        init {
            reload()
        }

        /** Reloads the selected recipe and updates its detail state. */
        fun reload() {
            if (reloadJob?.isActive == true || (mutableState.value as? RecipeDetailsUiState.Content)?.saving == true) return
            reloadJob =
                viewModelScope.launch {
                    mutableState.value = RecipeDetailsUiState.Loading
                    try {
                        when (val result = details(recipeId)) {
                            is DomainResult.Success -> {
                                val savedPortions = getPlannedPortions(recipeId)
                                mutableState.value =
                                    RecipeDetailsUiState.Content(
                                        recipe = result.value,
                                        portions = (savedPortions ?: result.value.baseServings).coerceIn(1, 99),
                                        savedPortions = savedPortions,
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

        /** Updates the displayed portion count for the current recipe. */
        fun changePortions(portions: Int) {
            mutableState.update { current ->
                if (current is RecipeDetailsUiState.Content && !current.saving) {
                    current.copy(portions = portions.coerceIn(1, 99))
                } else {
                    current
                }
            }
        }

        /** Adds the current recipe and selected portions to the meal plan. */
        fun addToPlan() {
            val current = mutableState.value as? RecipeDetailsUiState.Content ?: return
            if (current.saving || deleting.value) return
            mutableState.value = current.copy(saving = true)
            viewModelScope.launch {
                var planSaved = false
                try {
                    when (val selected = selectRecipe(current.recipe.id, current.portions)) {
                        is DomainResult.Failure -> {
                            mutableState.value = current.copy(saving = false)
                            mutableMessages.emit(selected.error.userMessage())
                        }

                        is DomainResult.Success -> {
                            planSaved = true
                            mutableState.value = current.copy(saving = true, savedPortions = current.portions)
                            // Обновление списка не удаляет ручные позиции и может запросить уточнение единиц.
                            val notice =
                                when (val generated = generateShopping()) {
                                    is DomainResult.Success -> {
                                        if (current.savedPortions == null) {
                                            "Рецепт добавлен в план. Список покупок обновлён."
                                        } else {
                                            "Порции сохранены. Список покупок обновлён."
                                        }
                                    }

                                    is DomainResult.Failure -> {
                                        when (val reason = generated.error) {
                                            is DomainError.ClarificationRequired -> {
                                                "Рецепт в плане. Уточни меру «${reason.ingredient}» для покупок."
                                            }

                                            else -> {
                                                "Рецепт в плане. Список покупок пока не обновлён."
                                            }
                                        }
                                    }
                                }
                            mutableState.value = current.copy(saving = false, savedPortions = current.portions)
                            mutableMessages.emit(notice)
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    mutableState.value =
                        current.copy(
                            saving = false,
                            savedPortions = if (planSaved) current.portions else current.savedPortions,
                        )
                    mutableMessages.emit(
                        if (planSaved) {
                            "План сохранён, но список покупок не обновлён. Повтори сохранение."
                        } else {
                            "Ошибка сохранения плана. Проверь данные и повтори."
                        },
                    )
                }
            }
        }

        /** Requests deletion of the current personal recipe. */
        fun deletePersonalRecipe() {
            if (!recipeId.startsWith("personal:") || deleting.value ||
                (mutableState.value as? RecipeDetailsUiState.Content)?.saving == true
            ) {
                return
            }
            viewModelScope.launch {
                deleting.value = true
                try {
                    when (val result = deletePersonal(recipeId)) {
                        is DomainResult.Success -> removedFlow.emit(Unit)
                        is DomainResult.Failure -> mutableMessages.emit(result.error.userMessage())
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    mutableMessages.emit("Не удалось удалить рецепт")
                } finally {
                    deleting.value = false
                }
            }
        }
    }
