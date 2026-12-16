package com.example.freshcook.presentation.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.usecase.CreateProductWithStockUseCase
import com.example.freshcook.presentation.common.userMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Manages add product UI state and delegates operations to domain use cases. */
@HiltViewModel
class AddProductViewModel
    @Inject
    constructor(
        private val create: CreateProductWithStockUseCase,
    ) : ViewModel() {
        val saving = MutableStateFlow(false)
        val errors = MutableStateFlow<Map<String, String>>(emptyMap())
        private val messagesFlow = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val messages = messagesFlow.asSharedFlow()
        private val savedFlow = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        val saved = savedFlow.asSharedFlow()

        /** Clears the current form validation and request errors. */
        fun clearErrors() {
            errors.value = emptyMap()
        }

        /** Validates and submits new product and stock information. */
        fun save(
            name: String,
            quantity: String,
            unit: MeasurementUnit,
            storage: String,
            expiry: String,
            gtin: String,
            withoutExpiry: Boolean,
            categoryId: String?,
            customImageUri: String?,
        ) {
            if (saving.value) return
            viewModelScope.launch {
                saving.value = true
                clearErrors()
                try {
                    when (val result = create(name, quantity, unit, storage, expiry, gtin, withoutExpiry, categoryId, customImageUri)) {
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
                    messagesFlow.emit("Не удалось сохранить продукт")
                } finally {
                    saving.value = false
                }
            }
        }
    }
