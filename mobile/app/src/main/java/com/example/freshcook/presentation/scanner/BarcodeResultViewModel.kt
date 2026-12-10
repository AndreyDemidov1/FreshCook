package com.example.freshcook.presentation.scanner

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.usecase.LookupProductWithSessionUseCase
import com.example.freshcook.domain.usecase.ObserveCurrentUserUseCase
import com.example.freshcook.presentation.common.userMessage
import com.example.freshcook.presentation.navigation.BarcodeResultRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface BarcodeLookupState {
    data object Loading : BarcodeLookupState

    data class Found(
        val product: Product,
    ) : BarcodeLookupState

    data class Unavailable(
        val explanation: String,
        val notFound: Boolean = false,
    ) : BarcodeLookupState
}

@HiltViewModel
class BarcodeResultViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val lookup: LookupProductWithSessionUseCase,
        private val observeCurrentUser: ObserveCurrentUserUseCase,
    ) : ViewModel() {
        val code = savedStateHandle.toRoute<BarcodeResultRoute>().gtin
        val state = MutableStateFlow<BarcodeLookupState>(BarcodeLookupState.Loading)

        private var lookupJob: Job? = null

        init {
            retry()
        }

        fun retry() {
            if (lookupJob?.isActive == true) return
            lookupJob =
                viewModelScope.launch {
                    state.value = BarcodeLookupState.Loading
                    try {
                        val result = lookup(code)
                        state.value =
                            when (result) {
                                is DomainResult.Success -> {
                                    BarcodeLookupState.Found(result.value)
                                }

                                is DomainResult.Failure -> {
                                    BarcodeLookupState.Unavailable(
                                        if (result.error == DomainError.AuthenticationRequired) {
                                            if (observeCurrentUser().value == null) {
                                                "Для поиска товара по штрихкоду нужно войти в аккаунт"
                                            } else {
                                                "Сессия не подтверждена сервером. Войди в аккаунт снова и повтори поиск."
                                            }
                                        } else if (result.error is DomainError.NotFound) {
                                            "В каталоге нет товара с этим штрихкодом. Можно добавить его вручную."
                                        } else {
                                            result.error.userMessage()
                                        },
                                        notFound = result.error is DomainError.NotFound,
                                    )
                                }
                            }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        state.value =
                            BarcodeLookupState.Unavailable(
                                "Не удалось выполнить поиск. Можно добавить продукт вручную",
                            )
                    }
                }
        }
    }
