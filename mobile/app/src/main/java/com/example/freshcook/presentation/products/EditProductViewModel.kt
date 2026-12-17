package com.example.freshcook.presentation.products

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.usecase.EditProductStockUseCase
import com.example.freshcook.domain.usecase.ObserveStockEntriesUseCase
import com.example.freshcook.presentation.common.userMessage
import com.example.freshcook.presentation.navigation.EditProductRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Manages edit product UI state and delegates operations to domain use cases. */
@HiltViewModel
class EditProductViewModel internal constructor(
    route: EditProductRoute,
    observeStock: ObserveStockEntriesUseCase,
    private val edit: EditProductStockUseCase,
) : ViewModel() {
    /** Resolves the typed navigation arguments in the Android entry point. */
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        observeStock: ObserveStockEntriesUseCase,
        edit: EditProductStockUseCase,
    ) : this(
        savedStateHandle.toRoute<EditProductRoute>(),
        observeStock,
        edit,
    )

    private val batchId = route.batchId
    val entry =
        observeStock()
            .map { entries -> entries.firstOrNull { it.batch.id == batchId } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val saving = MutableStateFlow(false)
    val errors = MutableStateFlow<Map<String, String>>(emptyMap())
    private val messagesFlow = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val messages = messagesFlow.asSharedFlow()
    private val savedFlow = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val saved = savedFlow.asSharedFlow()

    /** Submits edited product and stock information through the domain scenario. */
    fun save(
        name: String,
        quantity: String,
        unit: MeasurementUnit,
        storage: String,
        expiry: String,
        withoutExpiry: Boolean,
        categoryId: String?,
        gtin: String,
        customImageUri: String?,
    ) {
        val current: StockEntry = entry.value ?: return
        if (saving.value) return
        viewModelScope.launch {
            saving.value = true
            errors.value = emptyMap()
            try {
                when (
                    val result =
                        edit(
                            current,
                            name,
                            quantity,
                            unit,
                            storage,
                            expiry,
                            withoutExpiry,
                            categoryId,
                            gtin,
                            customImageUri,
                        )
                ) {
                    is DomainResult.Success -> {
                        savedFlow.emit(Unit)
                    }

                    is DomainResult.Failure -> {
                        when (val error = result.error) {
                            is DomainError.InvalidInput -> errors.value = mapOf(error.field to error.reason)
                            else -> messagesFlow.emit(error.userMessage())
                        }
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                messagesFlow.emit("Не удалось изменить продукт")
            } finally {
                saving.value = false
            }
        }
    }
}
