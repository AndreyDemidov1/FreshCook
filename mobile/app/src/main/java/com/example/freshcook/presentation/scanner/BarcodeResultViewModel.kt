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

/** State model used to render barcode lookup. */
sealed interface BarcodeLookupState {
    /** Represents an in-progress request or initial load. */
    data object Loading : BarcodeLookupState

    /** Represents a successful barcode lookup. */
    data class Found(
        val product: Product,
    ) : BarcodeLookupState

    /** Represents a barcode lookup that did not return a usable product. */
    data class Unavailable(
        val explanation: String,
        val notFound: Boolean = false,
    ) : BarcodeLookupState
}

/** Manages barcode result UI state and delegates operations to domain use cases. */
@HiltViewModel
class BarcodeResultViewModel internal constructor(
    route: BarcodeResultRoute,
    private val lookup: LookupProductWithSessionUseCase,
    private val observeCurrentUser: ObserveCurrentUserUseCase,
) : ViewModel() {
    /** Resolves the typed navigation arguments in the Android entry point. */
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        lookup: LookupProductWithSessionUseCase,
        observeCurrentUser: ObserveCurrentUserUseCase,
    ) : this(
        savedStateHandle.toRoute<BarcodeResultRoute>(),
        lookup,
        observeCurrentUser,
    )

    val code = route.gtin
    val state = MutableStateFlow<BarcodeLookupState>(BarcodeLookupState.Loading)

    private var lookupJob: Job? = null

    init {
        retry()
    }

    /** Repeats product lookup for the scanned barcode. */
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
