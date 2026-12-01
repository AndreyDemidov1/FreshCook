package com.example.freshcook.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.repository.AuthRepository
import com.example.freshcook.domain.usecase.RegisterUseCase
import com.example.freshcook.domain.usecase.ResetPasswordUseCase
import com.example.freshcook.domain.usecase.SignInUseCase
import com.example.freshcook.domain.usecase.UpdateProfileNameUseCase
import com.example.freshcook.presentation.common.userMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AccountEvent { SIGNED_IN, NEEDS_CONFIRMATION, RECOVERY_SENT, PROFILE_UPDATED, SIGNED_OUT, ACCOUNT_DELETED }

@HiltViewModel
class AccountViewModel
    @Inject
    constructor(
        private val repository: AuthRepository,
        private val signInUseCase: SignInUseCase,
        private val registerUseCase: RegisterUseCase,
        private val resetUseCase: ResetPasswordUseCase,
        private val updateNameUseCase: UpdateProfileNameUseCase,
    ) : ViewModel() {
        val user = repository.currentUser
        val busy = MutableStateFlow(false)
        val fieldErrors = MutableStateFlow<Map<String, String>>(emptyMap())
        private val messagesFlow = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val messages = messagesFlow.asSharedFlow()
        private val eventsFlow = MutableSharedFlow<AccountEvent>(extraBufferCapacity = 1)
        val events = eventsFlow.asSharedFlow()

        init {
            restoreSession()
        }

        /** Повторяем проверку сессии, когда приложение возвращается на передний план. */
        fun restoreSession() {
            viewModelScope.launch {
                when (val result = repository.restoreSession()) {
                    is DomainResult.Failure -> messagesFlow.emit(result.error.userMessage())
                    is DomainResult.Success -> Unit
                }
            }
        }

        fun clearErrors() {
            fieldErrors.value = emptyMap()
        }

        fun login(
            email: String,
            password: String,
        ) = runAction(AccountEvent.SIGNED_IN) { signInUseCase(email, password) }

        fun register(
            name: String,
            email: String,
            password: String,
        ) {
            if (busy.value) return
            viewModelScope.launch {
                busy.value = true
                clearErrors()
                try {
                    when (val result = registerUseCase(name, email, password)) {
                        is DomainResult.Failure -> {
                            showError(result.error)
                        }

                        is DomainResult.Success -> {
                            eventsFlow.emit(
                                if (result.value == null) AccountEvent.NEEDS_CONFIRMATION else AccountEvent.SIGNED_IN,
                            )
                        }
                    }
                } finally {
                    busy.value = false
                }
            }
        }

        fun recover(email: String) = runAction(AccountEvent.RECOVERY_SENT) { resetUseCase(email) }

        fun updateName(name: String) = runAction(AccountEvent.PROFILE_UPDATED) { updateNameUseCase(name) }

        fun logout() = runAction(AccountEvent.SIGNED_OUT) { repository.signOut() }

        fun deleteAccount() = runAction(AccountEvent.ACCOUNT_DELETED) { repository.deleteAccount() }

        private fun <T> runAction(
            event: AccountEvent,
            operation: suspend () -> DomainResult<T>,
        ) {
            if (busy.value) return
            viewModelScope.launch {
                busy.value = true
                clearErrors()
                try {
                    when (val result = operation()) {
                        is DomainResult.Success -> eventsFlow.emit(event)
                        is DomainResult.Failure -> showError(result.error)
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    messagesFlow.emit("Не удалось выполнить операцию. Попробуй ещё раз")
                } finally {
                    busy.value = false
                }
            }
        }

        private suspend fun showError(error: DomainError) {
            if (error is DomainError.InvalidInput) {
                fieldErrors.value = mapOf(error.field to error.reason)
            } else {
                messagesFlow.emit(error.userMessage())
            }
        }
    }
