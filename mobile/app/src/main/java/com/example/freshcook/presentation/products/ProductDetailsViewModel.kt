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

/** State model used to render product details. */
sealed interface ProductDetailsUiState {
    /** Represents an in-progress request or initial load. */
    data object Loading : ProductDetailsUiState

    /** Represents an entity that could not be found. */
    data object NotFound : ProductDetailsUiState

    /** Represents successfully loaded content. */
    data class Content(
        val entry: StockEntry,
    ) : ProductDetailsUiState

    /** Represents a failure that can be presented to the user. */
    data object Error : ProductDetailsUiState
}

/** Manages product details UI state and delegates operations to domain use cases. */
@HiltViewModel
class ProductDetailsViewModel internal constructor(
    route: ProductDetailsRoute,
    observeEntries: ObserveStockEntriesUseCase,
    private val deleteStock: DeleteProductStockUseCase,
) : ViewModel() {
    /** Resolves the typed navigation arguments in the Android entry point. */
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        observeEntries: ObserveStockEntriesUseCase,
        deleteStock: DeleteProductStockUseCase,
    ) : this(
        savedStateHandle.toRoute<ProductDetailsRoute>(),
        observeEntries,
        deleteStock,
    )

    private val batchId = route.batchId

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

    /** Requests deletion of the displayed product stock batch. */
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
