package com.example.freshcook.presentation.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.usecase.GetSavedRecipesUseCase
import com.example.freshcook.domain.usecase.SearchRecipesUseCase
import com.example.freshcook.presentation.common.userMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Manages recipes UI state and delegates operations to domain use cases. */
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

        private var searchJob: Job? = null
        private var savedJob: Job? = null

        init {
            reloadSaved()
        }

        /** Updates the recipe query and invalidates obsolete search state. */
        fun onQueryChange(query: String) {
            if (query == mutableState.value.query) return
            searchJob?.cancel()
            mutableState.update {
                it.copy(
                    query = query,
                    searching = false,
                    searched = false,
                    results = emptyList(),
                    searchError = null,
                    searchOffline = false,
                )
            }
        }

        /** Reloads the saved recipes and updates their loading or error state. */
        fun reloadSaved() {
            if (savedJob?.isActive == true) return
            savedJob =
                viewModelScope.launch {
                    mutableState.update { it.copy(loadingSaved = true, savedError = null) }
                    try {
                        when (val result = savedRecipes()) {
                            is DomainResult.Success -> {
                                mutableState.update {
                                    it.copy(
                                        saved = result.value.sortedBy { recipe -> recipe.title },
                                        loadingSaved = false,
                                        savedError = null,
                                    )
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

        /** Starts a search for the current query and tracks its result. */
        fun search() {
            val query = mutableState.value.query.trim()
            if (query.isBlank()) {
                mutableMessages.tryEmit("Введи название блюда")
                return
            }
            if (mutableState.value.searching) return
            mutableState.update {
                it.copy(searching = true, searched = false, results = emptyList(), searchError = null, searchOffline = false)
            }
            searchJob =
                viewModelScope.launch {
                    try {
                        val result = searchRecipes(query)
                        coroutineContext.ensureActive()
                        when (result) {
                            is DomainResult.Success -> {
                                mutableState.update {
                                    it.copy(searching = false, searched = true, results = result.value)
                                }
                            }

                            is DomainResult.Failure -> {
                                mutableState.update {
                                    it.copy(
                                        searching = false,
                                        searchError = result.error.userMessage(),
                                        searchOffline = result.error == DomainError.Offline,
                                    )
                                }
                            }
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        coroutineContext.ensureActive()
                        mutableState.update { it.copy(searching = false, searchError = "Не удалось получить рецепты") }
                    }
                }
        }
    }
