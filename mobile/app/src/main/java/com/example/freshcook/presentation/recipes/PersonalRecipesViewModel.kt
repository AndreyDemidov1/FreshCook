package com.example.freshcook.presentation.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.usecase.CreatePersonalRecipeUseCase
import com.example.freshcook.domain.usecase.GetSavedRecipesUseCase
import com.example.freshcook.domain.usecase.PersonalRecipeInput
import com.example.freshcook.presentation.common.userMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Manages personal recipes UI state and delegates operations to domain use cases. */
@HiltViewModel
class PersonalRecipesViewModel
    @Inject
    constructor(
        private val getSaved: GetSavedRecipesUseCase,
        private val create: CreatePersonalRecipeUseCase,
    ) : ViewModel() {
        val recipes = MutableStateFlow<List<Recipe>>(emptyList())
        val loading = MutableStateFlow(true)
        val saving = MutableStateFlow(false)
        val error = MutableStateFlow<String?>(null)
        private val eventsFlow = MutableSharedFlow<Recipe>(extraBufferCapacity = 1)
        val saved = eventsFlow.asSharedFlow()

        init {
            refresh()
        }

        /** Reloads the personal recipe collection. */
        fun refresh() {
            viewModelScope.launch {
                loading.value = true
                try {
                    when (val result = getSaved()) {
                        is DomainResult.Success -> {
                            recipes.value = result.value.filter { it.id.startsWith("personal:") }.sortedBy { it.title }
                            error.value = null
                        }

                        is DomainResult.Failure -> {
                            error.value = result.error.userMessage()
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    error.value = "Не удалось прочитать свои рецепты"
                } finally {
                    loading.value = false
                }
            }
        }

        /** Submits personal recipe input and reports the save result. */
        fun save(input: PersonalRecipeInput) {
            if (saving.value) return
            viewModelScope.launch {
                saving.value = true
                error.value = null
                try {
                    when (val result = create(input)) {
                        is DomainResult.Success -> {
                            eventsFlow.emit(result.value)
                        }

                        is DomainResult.Failure -> {
                            val problem = result.error
                            error.value = if (problem is DomainError.InvalidInput) problem.reason else problem.userMessage()
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    error.value = "Не удалось сохранить рецепт"
                } finally {
                    saving.value = false
                }
            }
        }
    }
