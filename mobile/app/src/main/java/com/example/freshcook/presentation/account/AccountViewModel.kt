package com.example.freshcook.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.usecase.DeleteAccountUseCase
import com.example.freshcook.domain.usecase.ObserveCurrentUserUseCase
import com.example.freshcook.domain.usecase.ObserveProfileAvatarUseCase
import com.example.freshcook.domain.usecase.RegisterUseCase
import com.example.freshcook.domain.usecase.ResetPasswordUseCase
import com.example.freshcook.domain.usecase.RestoreSessionUseCase
import com.example.freshcook.domain.usecase.SaveProfileAvatarUseCase
import com.example.freshcook.domain.usecase.SignInUseCase
import com.example.freshcook.domain.usecase.SignOutUseCase
import com.example.freshcook.domain.usecase.UpdateProfileNameUseCase
import com.example.freshcook.presentation.common.userMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** One-time account events consumed by the navigation and UI layer. */
enum class AccountEvent {
    SIGNED_IN,
    NEEDS_CONFIRMATION,
    RECOVERY_SENT,
    PROFILE_UPDATED,
    SIGNED_OUT,
    ACCOUNT_DELETED,
}

/** Failed account action retained for error presentation and retry. */
data class AccountActionFailure(
    val action: AccountEvent,
    val message: String,
    val confirmationEmail: String? = null,
)

/** State model used to render profile avatar. */
data class ProfileAvatarState(
    val userId: String,
    val imageUri: String?,
)

/** Manages account UI state and delegates operations to domain use cases. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AccountViewModel
    @Inject
    constructor(
        observeCurrentUser: ObserveCurrentUserUseCase,
        private val restore: RestoreSessionUseCase,
        private val signOut: SignOutUseCase,
        private val delete: DeleteAccountUseCase,
        private val signInUseCase: SignInUseCase,
        private val registerUseCase: RegisterUseCase,
        private val resetUseCase: ResetPasswordUseCase,
        private val updateNameUseCase: UpdateProfileNameUseCase,
        observeProfileAvatar: ObserveProfileAvatarUseCase,
        private val saveProfileAvatar: SaveProfileAvatarUseCase,
    ) : ViewModel() {
        val user = observeCurrentUser()
        val avatar: StateFlow<ProfileAvatarState?> =
            user
                .map { it?.id }
                .distinctUntilChanged()
                .flatMapLatest { id ->
                    if (id == null) {
                        flowOf<ProfileAvatarState?>(null)
                    } else {
                        observeProfileAvatar(id).map { ProfileAvatarState(id, it) }
                    }
                }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
        val busy = MutableStateFlow(false)
        private val mutableConfirmationEmail = MutableStateFlow("")
        val confirmationEmail: StateFlow<String> = mutableConfirmationEmail
        val fieldErrors = MutableStateFlow<Map<String, String>>(emptyMap())
        private val mutableActionFailure = MutableStateFlow<AccountActionFailure?>(null)
        val actionFailure: StateFlow<AccountActionFailure?> = mutableActionFailure
        private val actionFailureEventsFlow = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val actionFailureEvents = actionFailureEventsFlow.asSharedFlow()
        private val mutableSessionError = MutableStateFlow<String?>(null)
        val sessionError: StateFlow<String?> = mutableSessionError
        private var restoreJob: Job? = null
        private val messagesFlow = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val messages = messagesFlow.asSharedFlow()
        private val eventsFlow = MutableSharedFlow<AccountEvent>(extraBufferCapacity = 1)
        val events = eventsFlow.asSharedFlow()

        init {
            restoreSession()
        }

        /** Повторяем проверку сессии, когда приложение возвращается на передний план. */
        fun restoreSession() {
            if (restoreJob?.isActive == true || busy.value) return
            mutableSessionError.value = null
            restoreJob =
                viewModelScope.launch {
                    try {
                        mutableSessionError.value =
                            when (val result = restore()) {
                                is DomainResult.Failure -> result.error.userMessage()
                                is DomainResult.Success -> null
                            }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        mutableSessionError.value = "Не удалось проверить сессию. Повтори попытку."
                    }
                }
        }

        /** Clears the current form validation and request errors. */
        fun clearErrors() {
            fieldErrors.value = emptyMap()
            mutableActionFailure.value = null
        }

        /** Starts sign-in with the supplied credentials and updates account UI state. */
        fun login(
            email: String,
            password: String,
        ) = runAction(AccountEvent.SIGNED_IN, loginEmail = email.trim()) { signInUseCase(email, password) }

        /** Creates an account using the supplied registration data. */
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
                            showError(AccountEvent.NEEDS_CONFIRMATION, result.error)
                        }

                        is DomainResult.Success -> {
                            mutableSessionError.value = null
                            if (result.value == null) mutableConfirmationEmail.value = email.trim()
                            eventsFlow.emit(
                                if (result.value == null) AccountEvent.NEEDS_CONFIRMATION else AccountEvent.SIGNED_IN,
                            )
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    showActionFailure(AccountEvent.NEEDS_CONFIRMATION, "Не удалось выполнить регистрацию")
                } finally {
                    busy.value = false
                }
            }
        }

        /** Requests a password recovery message. */
        fun recover(email: String) =
            runAction(AccountEvent.RECOVERY_SENT) {
                resetUseCase(email).also {
                    if (it is DomainResult.Success) mutableConfirmationEmail.value = email.trim()
                }
            }

        /** Requests a display name change and updates account UI state. */
        fun updateName(name: String) = runAction(AccountEvent.PROFILE_UPDATED) { updateNameUseCase(name) }

        /** Requests an avatar update for the specified account. */
        fun updateAvatar(
            userId: String,
            imageUri: String?,
        ) {
            if (busy.value || user.value?.id != userId) return
            busy.value = true
            viewModelScope.launch {
                try {
                    when (val result = saveProfileAvatar(userId, imageUri)) {
                        is DomainResult.Success -> messagesFlow.emit("Фотография профиля сохранена")
                        is DomainResult.Failure -> messagesFlow.emit(result.error.userMessage())
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    messagesFlow.emit("Не удалось сохранить фотографию профиля")
                } finally {
                    busy.value = false
                }
            }
        }

        /** Starts sign-out and reports its outcome to the account UI. */
        fun logout() = runAction(AccountEvent.SIGNED_OUT) { signOut() }

        /** Requests deletion of the authenticated account. */
        fun deleteAccount() = runAction(AccountEvent.ACCOUNT_DELETED) { delete() }

        private fun <T> runAction(
            event: AccountEvent,
            loginEmail: String? = null,
            operation: suspend () -> DomainResult<T>,
        ) {
            if (busy.value) return
            viewModelScope.launch {
                busy.value = true
                clearErrors()
                try {
                    when (val result = operation()) {
                        is DomainResult.Success -> {
                            if (event == AccountEvent.SIGNED_IN || event == AccountEvent.SIGNED_OUT ||
                                event == AccountEvent.ACCOUNT_DELETED
                            ) {
                                mutableSessionError.value = null
                            }
                            eventsFlow.emit(event)
                        }

                        is DomainResult.Failure -> {
                            if (event == AccountEvent.SIGNED_IN &&
                                result.error == DomainError.EmailNotConfirmed && loginEmail != null
                            ) {
                                showActionFailure(event, result.error.userMessage(), confirmationEmail = loginEmail)
                            } else {
                                showError(event, result.error)
                            }
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    showActionFailure(event, "Не удалось выполнить операцию. Попробуй ещё раз")
                } finally {
                    busy.value = false
                }
            }
        }

        private suspend fun showError(
            action: AccountEvent,
            error: DomainError,
        ) {
            if (error is DomainError.InvalidInput && error.field in setOf("email", "password", "name")) {
                fieldErrors.value = mapOf(error.field to error.reason)
            } else {
                showActionFailure(action, error.userMessage())
            }
        }

        private suspend fun showActionFailure(
            action: AccountEvent,
            message: String,
            confirmationEmail: String? = null,
        ) {
            mutableActionFailure.value = AccountActionFailure(action, message, confirmationEmail)
            actionFailureEventsFlow.emit(message)
        }
    }
