package com.example.freshcook.presentation.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.usecase.ObserveStockEntriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Manages calendar UI state and delegates operations to domain use cases. */
@HiltViewModel
class CalendarViewModel
    @Inject
    constructor(
        observeStock: ObserveStockEntriesUseCase,
    ) : ViewModel() {
        val entries: StateFlow<List<StockEntry>> =
            observeStock()
                .catch { error -> if (error is CancellationException) throw error else emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    }
