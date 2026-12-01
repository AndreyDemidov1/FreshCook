package com.example.freshcook.presentation.products

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.usecase.DeleteProductStockUseCase
import com.example.freshcook.domain.usecase.ObserveStockEntriesUseCase
import com.example.freshcook.presentation.common.userMessage
import com.example.freshcook.presentation.navigation.ProductDetailsRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ProductDetailsUiState {
    data object Loading : ProductDetailsUiState

    data object NotFound : ProductDetailsUiState

    data class Content(
        val entry: StockEntry,
    ) : ProductDetailsUiState

    data object Error : ProductDetailsUiState
}

@HiltViewModel
class ProductDetailsViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        observeEntries: ObserveStockEntriesUseCase,
        private val deleteStock: DeleteProductStockUseCase,
    ) : ViewModel() {
        private val batchId = savedStateHandle.toRoute<ProductDetailsRoute>().batchId

        val uiState: StateFlow<ProductDetailsUiState> =
            observeEntries()
                .map { entries ->
                    val entry = entries.firstOrNull { it.batch.id == batchId }
                    val next: ProductDetailsUiState =
                        entry?.let { ProductDetailsUiState.Content(it) } ?: ProductDetailsUiState.NotFound
                    next
                }.onStart { emit(ProductDetailsUiState.Loading) }
                .catch { error ->
                    if (error is CancellationException) throw error
                    emit(ProductDetailsUiState.Error)
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProductDetailsUiState.Loading)

        val deleting = MutableStateFlow(false)
        private val deletedFlow = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        val deleted = deletedFlow.asSharedFlow()
        private val messagesFlow = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val messages = messagesFlow.asSharedFlow()

        fun delete() {
            if (deleting.value) return
            viewModelScope.launch {
                deleting.value = true
                try {
                    when (val result = deleteStock(batchId)) {
                        is DomainResult.Success -> deletedFlow.emit(Unit)
                        is DomainResult.Failure -> messagesFlow.emit(result.error.userMessage())
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    messagesFlow.emit("Не удалось удалить продукт")
                } finally {
                    deleting.value = false
                }
            }
        }
    }
