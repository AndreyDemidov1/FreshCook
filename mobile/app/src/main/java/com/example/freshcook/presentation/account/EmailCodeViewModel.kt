package com.example.freshcook.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.EmailAuthPurpose
import com.example.freshcook.domain.model.VerifiedEmailCode
import com.example.freshcook.domain.usecase.ChangePasswordFromEmailUseCase
import com.example.freshcook.domain.usecase.ResendConfirmationUseCase
import com.example.freshcook.domain.usecase.ResetPasswordUseCase
import com.example.freshcook.domain.usecase.VerifyEmailCodeUseCase
import com.example.freshcook.presentation.common.userMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Stages of email verification and password recovery. */
enum class EmailCodeStage { CODE, RECOVERY, CONFIRMED, PASSWORD_CHANGED }

/** State of email verification, resending and password recovery displayed by the OTP screen. */
data class EmailCodeState(
    val stage: EmailCodeStage = EmailCodeStage.CODE,
    val purpose: EmailAuthPurpose = EmailAuthPurpose.CONFIRMATION,
    val email: String = "",
    val busy: Boolean = false,
    val resending: Boolean = false,
    val secondsUntilResend: Int = 0,
    val fieldErrors: Map<String, String> = emptyMap(),
    val retry: Boolean = false,
    val retryResend: Boolean = false,
)

/** A navigation-scoped holder for temporary credentials. No OTP or password is persisted. */
@HiltViewModel
class EmailCodeViewModel
    @Inject
    constructor(
        private val verifyCode: VerifyEmailCodeUseCase,
        private val changePassword: ChangePasswordFromEmailUseCase,
        private val resendConfirmation: ResendConfirmationUseCase,
        private val resetPassword: ResetPasswordUseCase,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow(EmailCodeState())
        val state = mutableState.asStateFlow()
        private val mutableMessages = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val messages = mutableMessages.asSharedFlow()
        private var verified: VerifiedEmailCode? = null
        private var initialized = false
        private var timer: Job? = null

        /** Initializes the OTP flow with its email and recovery mode. */
        fun initialize(
            email: String,
            recovery: Boolean,
        ) {
            if (initialized) return
            initialized = true
            mutableState.value =
                EmailCodeState(
                    purpose = if (recovery) EmailAuthPurpose.RECOVERY else EmailAuthPurpose.CONFIRMATION,
                    email = email,
                )
            if (email.isNotBlank()) startCooldown()
        }

        /** Updates the email used by the confirmation or recovery flow. */
        fun changeEmail(email: String) {
            val current = mutableState.value
            if (current.busy || current.stage != EmailCodeStage.CODE) return
            mutableState.value = current.copy(email = email, fieldErrors = emptyMap(), retry = false, retryResend = false)
        }

        /** Starts OTP verification for the current email and purpose. */
        fun verify(code: String) {
            val current = mutableState.value
            if (current.busy || current.stage != EmailCodeStage.CODE || !initialized) return
            mutableState.value = current.copy(busy = true, fieldErrors = emptyMap(), retry = false)
            viewModelScope.launch {
                when (val result = verifyCode(current.email, code, current.purpose)) {
                    is DomainResult.Success -> {
                        val value = result.value
                        val recovery = value.purpose == EmailAuthPurpose.RECOVERY
                        verified = if (recovery) value else null
                        timer?.cancel()
                        mutableState.value =
                            mutableState.value.copy(
                                stage = if (recovery) EmailCodeStage.RECOVERY else EmailCodeStage.CONFIRMED,
                                email = value.email,
                                busy = false,
                            )
                    }

                    is DomainResult.Failure -> {
                        val error = result.error
                        if (error == DomainError.AuthenticationRequired) {
                            mutableState.value = mutableState.value.copy(busy = false)
                            mutableMessages.emit("Код неверный или истёк. Проверь письмо или запроси новый код.")
                        } else {
                            showError(error)
                        }
                    }
                }
            }
        }

        /** Requests a new code and updates the resend state. */
        fun resend() {
            val current = mutableState.value
            if (current.busy || current.stage != EmailCodeStage.CODE || current.secondsUntilResend > 0 || !initialized) return
            mutableState.value = current.copy(busy = true, resending = true, fieldErrors = emptyMap(), retryResend = false)
            viewModelScope.launch {
                val result =
                    if (current.purpose == EmailAuthPurpose.RECOVERY) {
                        resetPassword(current.email)
                    } else {
                        resendConfirmation(current.email)
                    }
                when (result) {
                    is DomainResult.Success -> {
                        mutableState.value = mutableState.value.copy(busy = false, resending = false, retry = false)
                        startCooldown()
                        mutableMessages.emit("Если адрес подходит для этой операции, новый код отправлен. Проверь почту.")
                    }

                    is DomainResult.Failure -> {
                        showError(result.error, resending = true)
                        if (result.error == DomainError.RateLimited) startCooldown()
                    }
                }
            }
        }

        /** Validates and submits a new password for the verified recovery flow. */
        fun savePassword(
            password: String,
            confirmation: String,
        ) {
            val grant = verified ?: return
            val current = mutableState.value
            if (current.stage != EmailCodeStage.RECOVERY || current.busy) return
            mutableState.value = current.copy(busy = true, fieldErrors = emptyMap(), retry = false)
            viewModelScope.launch {
                when (val result = changePassword(grant, password, confirmation)) {
                    is DomainResult.Success -> {
                        verified = null
                        mutableState.value = mutableState.value.copy(stage = EmailCodeStage.PASSWORD_CHANGED, busy = false)
                    }

                    is DomainResult.Failure -> {
                        if (result.error == DomainError.AuthenticationRequired) {
                            verified = null
                            mutableState.value = mutableState.value.copy(stage = EmailCodeStage.CODE, busy = false)
                            startCooldown(0)
                            mutableMessages.emit("Срок действия подтверждения истёк. Запроси новый код.")
                        } else {
                            showError(result.error)
                        }
                    }
                }
            }
        }

        private suspend fun showError(
            error: DomainError,
            resending: Boolean = false,
        ) {
            val current = mutableState.value
            mutableState.value =
                if (error is DomainError.InvalidInput) {
                    current.copy(busy = false, resending = false, fieldErrors = mapOf(error.field to error.reason))
                } else {
                    current.copy(busy = false, resending = false, retry = !resending, retryResend = resending)
                }
            if (error !is DomainError.InvalidInput) mutableMessages.emit(error.userMessage())
        }

        private fun startCooldown(seconds: Int = 60) {
            timer?.cancel()
            mutableState.value = mutableState.value.copy(secondsUntilResend = seconds)
            timer =
                viewModelScope.launch {
                    repeat(seconds) {
                        delay(1_000)
                        val current = mutableState.value
                        mutableState.value = current.copy(secondsUntilResend = (current.secondsUntilResend - 1).coerceAtLeast(0))
                    }
                }
        }
    }
