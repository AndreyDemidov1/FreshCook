package com.example.freshcook.presentation.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshcook.domain.usecase.ObserveStockEntriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

/** Manages products UI state and delegates operations to domain use cases. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProductsViewModel
    @Inject
    constructor(
        private val observeStock: ObserveStockEntriesUseCase,
    ) : ViewModel() {
        private val refreshCounter = MutableStateFlow(0)

        val uiState: StateFlow<ProductsUiState> =
            refreshCounter
                .flatMapLatest {
                    observeStock()
                        .map { entries -> stockToUiState(entries, LocalDate.now()) }
                        .onStart { emit(ProductsUiState.Loading) }
                        .catch { error ->
                            if (error is CancellationException) throw error
                            emit(ProductsUiState.Error("Не удалось загрузить локальные продукты. Повтори попытку."))
                        }
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProductsUiState.Loading)

        /** Restarts observation of stock entries after a loading failure. */
        fun retry() {
            refreshCounter.value++
        }
    }
