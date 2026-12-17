package com.example.freshcook.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.usecase.GetSavedRecipesUseCase
import com.example.freshcook.domain.usecase.ObserveStockEntriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Manages sync overview UI state and delegates operations to domain use cases. */
@HiltViewModel
class SyncOverviewViewModel
    @Inject
    constructor(
        observeStock: ObserveStockEntriesUseCase,
        private val saved: GetSavedRecipesUseCase,
    ) : ViewModel() {
        val stocks = observeStock().map { it.size }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
        val recipeCount = MutableStateFlow(0)

        init {
            viewModelScope.launch {
                try {
                    when (val result = saved()) {
                        is DomainResult.Success -> recipeCount.value = result.value.size
                        is DomainResult.Failure -> Unit
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    // The overview must never crash because of an inaccessible local cache.
                }
            }
        }
    }
