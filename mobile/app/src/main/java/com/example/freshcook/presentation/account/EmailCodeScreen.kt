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
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.input.KeyboardType
import com.example.freshcook.R
import com.example.freshcook.domain.model.EMAIL_CODE_LENGTH
import com.example.freshcook.domain.model.EmailAuthPurpose
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookOtpField
import com.example.freshcook.presentation.ui.components.FreshCookPasswordField
import com.example.freshcook.presentation.ui.components.FreshCookTextField

/** Renders the email code screen from the supplied state and event callbacks. */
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
    val texts = LocalResources.current
    var code by remember(state.stage, state.email) { mutableStateOf("") }
    var password by remember(state.stage) { mutableStateOf("") }
    var confirmation by remember(state.stage) { mutableStateOf("") }
    val recovery = state.purpose == EmailAuthPurpose.RECOVERY
    FreshCookScreenFrame(
        if (state.stage == EmailCodeStage.RECOVERY) {
            texts.getString(R.string.new_password)
        } else if (recovery) {
            texts.getString(R.string.recovery)
        } else {
            texts.getString(R.string.confirmation)
        },
        texts.getString(R.string.bezopasnost_akkaunta),
        darkTheme,
        onThemeChange,
        if (state.busy) null else onBack,
        snackbarHost = snackbarHost,
        content = {
            when (state.stage) {
                EmailCodeStage.CODE -> {
                    item { Text(texts.getString(R.string.vvedi_kod_iz_pisma), style = MaterialTheme.typography.titleLarge) }
                    item {
                        Text(texts.getString(R.string.pismo_mozhno_otkryt_na))
                    }
                    item {
                        FreshCookTextField(
                            state.email,
                            onEmailChange,
                            texts.getString(R.string.email),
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
                            if (state.retry) texts.getString(R.string.retry) else texts.getString(R.string.confirm),
                            { onVerify(code) },
                            Modifier.fillMaxWidth(),
                            enabled = !state.busy && code.length == EMAIL_CODE_LENGTH && state.email.isNotBlank(),
                            isLoading = state.busy && !state.resending,
                        )
                    }
                    item {
                        val label =
                            when {
                                state.secondsUntilResend > 0 -> texts.getString(R.string.otpravit_kod_cherez_s, state.secondsUntilResend)
                                state.retryResend -> texts.getString(R.string.povtorit_otpravku)
                                else -> texts.getString(R.string.resend_code)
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
                    item { Text(texts.getString(R.string.pochta_podtverzhdena), style = MaterialTheme.typography.titleLarge) }
                    item { Text(texts.getString(R.string.adres_podtverzhdyon_teper_mozhno, state.email)) }
                    item { FreshCookButton(texts.getString(R.string.pereyti_ko_vkhodu), onLogin, Modifier.fillMaxWidth()) }
                }

                EmailCodeStage.RECOVERY -> {
                    item { Text(texts.getString(R.string.zaday_novyy_parol), style = MaterialTheme.typography.titleLarge) }
                    item { Text(texts.getString(R.string.smena_parolya_dlya, state.email)) }
                    item {
                        FreshCookPasswordField(
                            password,
                            { password = it },
                            texts.getString(R.string.new_password),
                            placeholder = texts.getString(R.string.ne_menee_simvolov),
                            error = state.fieldErrors["password"],
                            enabled = !state.busy,
                        )
                    }
                    item {
                        FreshCookPasswordField(
                            confirmation,
                            { confirmation = it },
                            texts.getString(R.string.povtori_parol),
                            error = state.fieldErrors["confirmation"],
                            enabled = !state.busy,
                        )
                    }
                    item {
                        FreshCookButton(
                            if (state.retry) texts.getString(R.string.retry) else texts.getString(R.string.save_password),
                            { onSave(password, confirmation) },
                            Modifier.fillMaxWidth(),
                            isLoading = state.busy,
                        )
                    }
                }

                EmailCodeStage.PASSWORD_CHANGED -> {
                    item { Text(texts.getString(R.string.parol_izmenyon), style = MaterialTheme.typography.titleLarge) }
                    item { Text(texts.getString(R.string.teper_dlya_vkhoda_v, state.email)) }
                    item { FreshCookButton(texts.getString(R.string.pereyti_ko_vkhodu), onLogin, Modifier.fillMaxWidth()) }
                }
            }
        },
    )
}
