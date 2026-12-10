package com.example.freshcook.presentation.account

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.example.freshcook.domain.model.EMAIL_CODE_LENGTH
import com.example.freshcook.domain.model.EmailAuthPurpose
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookOtpField
import com.example.freshcook.presentation.ui.components.FreshCookPasswordField
import com.example.freshcook.presentation.ui.components.FreshCookTextField

@Composable
fun EmailCodeScreen(
    state: EmailCodeState,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onEmailChange: (String) -> Unit,
    onVerify: (String) -> Unit,
    onResend: () -> Unit,
    onSave: (String, String) -> Unit,
    onLogin: () -> Unit,
    snackbarHost: @Composable () -> Unit,
) {
    var code by remember(state.stage, state.email) { mutableStateOf("") }
    var password by remember(state.stage) { mutableStateOf("") }
    var confirmation by remember(state.stage) { mutableStateOf("") }
    val recovery = state.purpose == EmailAuthPurpose.RECOVERY
    FreshCookScreenFrame(
        if (state.stage == EmailCodeStage.RECOVERY) {
            "Новый пароль"
        } else if (recovery) {
            "Восстановление"
        } else {
            "Подтверждение"
        },
        "Безопасность аккаунта",
        darkTheme,
        onThemeChange,
        if (state.busy) null else onBack,
        snackbarHost = snackbarHost,
        content = {
            when (state.stage) {
                EmailCodeStage.CODE -> {
                    item { Text("Введи код из письма", style = MaterialTheme.typography.titleLarge) }
                    item {
                        Text("Письмо можно открыть на любом устройстве. Если его нет, проверь папку «Спам».")
                    }
                    item {
                        FreshCookTextField(
                            state.email,
                            onEmailChange,
                            "Электронная почта",
                            error = state.fieldErrors["email"],
                            enabled = !state.busy,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        )
                    }
                    item {
                        FreshCookOtpField(
                            value = code,
                            onValueChange = { code = it },
                            error = state.fieldErrors["code"],
                            enabled = !state.busy,
                        )
                    }
                    item {
                        FreshCookButton(
                            if (state.retry) "Повторить" else "Подтвердить",
                            { onVerify(code) },
                            Modifier.fillMaxWidth(),
                            enabled = !state.busy && code.length == EMAIL_CODE_LENGTH && state.email.isNotBlank(),
                            isLoading = state.busy && !state.resending,
                        )
                    }
                    item {
                        val label =
                            when {
                                state.secondsUntilResend > 0 -> "Отправить код через ${state.secondsUntilResend} с"
                                state.retryResend -> "Повторить отправку"
                                else -> "Отправить код повторно"
                            }
                        FreshCookButton(
                            label,
                            onResend,
                            Modifier.fillMaxWidth(),
                            enabled = !state.busy && state.secondsUntilResend == 0 && state.email.isNotBlank(),
                            isLoading = state.resending,
                            style = FreshCookButtonStyle.SECONDARY,
                        )
                    }
                }

                EmailCodeStage.CONFIRMED -> {
                    item { Text("Почта подтверждена", style = MaterialTheme.typography.titleLarge) }
                    item { Text("Адрес ${state.email} подтверждён. Теперь можно войти в аккаунт.") }
                    item { FreshCookButton("Перейти ко входу", onLogin, Modifier.fillMaxWidth()) }
                }

                EmailCodeStage.RECOVERY -> {
                    item { Text("Задай новый пароль", style = MaterialTheme.typography.titleLarge) }
                    item { Text("Смена пароля для ${state.email}.") }
                    item {
                        FreshCookPasswordField(
                            password,
                            { password = it },
                            "Новый пароль",
                            placeholder = "Не менее 8 символов",
                            error = state.fieldErrors["password"],
                            enabled = !state.busy,
                        )
                    }
                    item {
                        FreshCookPasswordField(
                            confirmation,
                            { confirmation = it },
                            "Повтори пароль",
                            error = state.fieldErrors["confirmation"],
                            enabled = !state.busy,
                        )
                    }
                    item {
                        FreshCookButton(
                            if (state.retry) "Повторить" else "Сохранить пароль",
                            { onSave(password, confirmation) },
                            Modifier.fillMaxWidth(),
                            isLoading = state.busy,
                        )
                    }
                }

                EmailCodeStage.PASSWORD_CHANGED -> {
                    item { Text("Пароль изменён", style = MaterialTheme.typography.titleLarge) }
                    item { Text("Теперь для входа в аккаунт ${state.email} используй новый пароль.") }
                    item { FreshCookButton("Перейти ко входу", onLogin, Modifier.fillMaxWidth()) }
                }
            }
        },
    )
}
