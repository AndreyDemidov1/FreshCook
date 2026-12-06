package com.example.freshcook.presentation.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.usecase.GenerateShoppingListUseCase
import com.example.freshcook.domain.usecase.ManageManualShoppingItemUseCase
import com.example.freshcook.domain.usecase.ManualShoppingAction
import com.example.freshcook.domain.usecase.ObserveShoppingItemsUseCase
import com.example.freshcook.domain.usecase.SetShoppingItemCheckedUseCase
import com.example.freshcook.presentation.common.userMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ShoppingViewModel
    @Inject
    constructor(
        private val observe: ObserveShoppingItemsUseCase,
        private val manage: ManageManualShoppingItemUseCase,
        private val generate: GenerateShoppingListUseCase,
        private val setChecked: SetShoppingItemCheckedUseCase,
    ) : ViewModel() {
        private val mutations = Mutex()
        private val mutableState = MutableStateFlow(ShoppingUiState())
        val uiState: StateFlow<ShoppingUiState> = mutableState
        private val mutableMessages = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val messages = mutableMessages.asSharedFlow()

        init {
            viewModelScope.launch {
                try {
                    observe().collectLatest { items ->
                        mutableState.update { it.copy(loading = false, items = items, error = null) }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    mutableState.update { it.copy(loading = false, error = "Не удалось прочитать список покупок") }
                }
            }
        }

        fun addManual(
            name: String,
            rawQuantity: String,
            unit: MeasurementUnit,
        ) {
            if (mutableState.value.busy) return
            val quantity = rawQuantity.trim().replace(',', '.').toBigDecimalOrNull()
            if (name.isBlank() || quantity == null || quantity.signum() <= 0) {
                mutableMessages.tryEmit("Укажи название и положительное количество")
                return
            }
            runAction(
                ManualShoppingAction.Save(
                    id = UUID.randomUUID().toString(),
                    name = name.trim(),
                    quantity = quantity,
                    unit = unit,
                ),
            )
        }

        fun setChecked(
            id: String,
            checked: Boolean,
        ) {
            if (mutableState.value.busy || id in mutableState.value.pendingChecks) return
            mutableState.update { it.copy(pendingChecks = it.pendingChecks + id) }
            viewModelScope.launch {
                try {
                    when (val result = mutations.withLock { setChecked.invoke(id, checked) }) {
                        is DomainResult.Success -> Unit
                        is DomainResult.Failure -> mutableMessages.emit(result.error.userMessage())
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    mutableMessages.emit("Не удалось отметить покупку")
                } finally {
                    mutableState.update { it.copy(pendingChecks = it.pendingChecks - id) }
                }
            }
        }

        fun delete(id: String) {
            runAction(ManualShoppingAction.Remove(id))
        }

        private fun runAction(action: ManualShoppingAction) {
            if (mutableState.value.busy) return
            mutableState.update { it.copy(busy = true) }
            viewModelScope.launch {
                try {
                    when (val result = mutations.withLock { manage(action) }) {
                        is DomainResult.Success -> {
                            mutableState.update { it.copy(busy = false) }
                        }

                        is DomainResult.Failure -> {
                            mutableState.update { it.copy(busy = false) }
                            mutableMessages.emit(result.error.userMessage())
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    mutableState.update { it.copy(busy = false) }
                    mutableMessages.emit("Не удалось изменить список покупок")
                }
            }
        }

        fun refreshGenerated() {
            if (mutableState.value.busy) return
            mutableState.update { it.copy(busy = true) }
            viewModelScope.launch {
                try {
                    when (val result = mutations.withLock { generate() }) {
                        is DomainResult.Success -> {
                            mutableState.update { it.copy(busy = false) }
                            mutableMessages.emit("Список покупок обновлён из плана")
                        }

                        is DomainResult.Failure -> {
                            mutableState.update { it.copy(busy = false) }
                            mutableMessages.emit(result.error.userMessage())
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    mutableState.update { it.copy(busy = false) }
                    mutableMessages.emit("Не удалось рассчитать покупки")
                }
            }
        }
    }
