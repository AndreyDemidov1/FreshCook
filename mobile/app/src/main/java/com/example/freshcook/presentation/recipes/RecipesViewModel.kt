package com.example.freshcook.presentation.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.usecase.GetSavedRecipesUseCase
import com.example.freshcook.domain.usecase.SearchRecipesUseCase
import com.example.freshcook.presentation.common.userMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipesViewModel
    @Inject
    constructor(
        private val savedRecipes: GetSavedRecipesUseCase,
        private val searchRecipes: SearchRecipesUseCase,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow(RecipesUiState())
        val uiState: StateFlow<RecipesUiState> = mutableState
        private val mutableMessages = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val messages = mutableMessages.asSharedFlow()

        init {
            reloadSaved()
        }

        fun onQueryChange(query: String) {
            mutableState.update { it.copy(query = query, searched = false, results = emptyList()) }
        }

        fun reloadSaved() {
            viewModelScope.launch {
                try {
                    when (val result = savedRecipes()) {
                        is DomainResult.Success -> {
                            mutableState.update {
                                it.copy(saved = result.value.sortedBy { recipe -> recipe.title }, loadingSaved = false, savedError = null)
                            }
                        }

                        is DomainResult.Failure -> {
                            mutableState.update {
                                it.copy(loadingSaved = false, savedError = result.error.userMessage())
                            }
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    mutableState.update { it.copy(loadingSaved = false, savedError = "Не удалось прочитать сохранённые рецепты") }
                }
            }
        }

        fun search() {
            val query = mutableState.value.query.trim()
            if (query.isBlank()) {
                mutableMessages.tryEmit("Введи название блюда")
                return
            }
            if (mutableState.value.searching) return
            viewModelScope.launch {
                mutableState.update { it.copy(searching = true, searched = false, results = emptyList()) }
                try {
                    when (val result = searchRecipes(query)) {
                        is DomainResult.Success -> {
                            mutableState.update {
                                it.copy(searching = false, searched = true, results = result.value)
                            }
                        }

                        is DomainResult.Failure -> {
                            mutableState.update { it.copy(searching = false) }
                            mutableMessages.emit(result.error.userMessage())
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    mutableState.update { it.copy(searching = false) }
                    mutableMessages.emit("Не удалось получить рецепты")
                }
            }
        }
    }
