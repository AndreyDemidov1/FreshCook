package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.freshcook.R

/**
 * Поле пароля в стиле FreshCook.
 * По умолчанию пароль скрыт (перечёркнутый глаз). При показе пароля отображается открытый глаз.
 * Состояние видимости сохраняется при пересоздании composable.
 */
@Composable
fun FreshCookPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    enabled: Boolean = true,
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    PasswordFieldContent(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        error = error,
        enabled = enabled,
        passwordVisible = passwordVisible,
        onVisibilityChange = { passwordVisible = it },
    )
}

/** Отдельная функция для Preview двух состояний без дублирования самого поля. */
@Composable
internal fun PasswordFieldContent(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    passwordVisible: Boolean,
    onVisibilityChange: (Boolean) -> Unit,
) {
    val texts = LocalResources.current
    FreshCookTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        error = error,
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(
                onClick = { onVisibilityChange(!passwordVisible) },
                enabled = enabled,
                modifier =
                    Modifier.semantics {
                        contentDescription =
                            if (passwordVisible) texts.getString(R.string.hide_password) else texts.getString(R.string.show_password)
                        stateDescription =
                            if (passwordVisible) texts.getString(R.string.password_visible) else texts.getString(R.string.password_hidden)
                    },
            ) {
                Icon(
                    painter =
                        painterResource(
                            id = if (passwordVisible) R.drawable.ic_eye_open else R.drawable.ic_eye_off,
                        ),
                    contentDescription = null, // Описание кнопки задано через semantics.
                    modifier = Modifier.size(24.dp),
                    tint =
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = if (enabled) 1f else 0.38f,
                        ),
                )
            }
        },
    )
}
