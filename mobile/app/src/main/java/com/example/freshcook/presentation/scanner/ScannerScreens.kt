package com.example.freshcook.presentation.scanner

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.example.freshcook.domain.common.gtinValidationError
import com.example.freshcook.domain.common.isValidGtin
import com.example.freshcook.presentation.common.Practice19Frame
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookScreenState
import com.example.freshcook.presentation.ui.components.FreshCookStatePanel
import com.example.freshcook.presentation.ui.components.FreshCookTextField

@Composable
fun BarcodeScannerScreen(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onCode: (String) -> Unit,
    snackbarHost: @Composable () -> Unit,
) {
    var manualCode by rememberSaveable { mutableStateOf("") }
    val code = manualCode.trim()

    Practice19Frame(
        "Штрихкод товара",
        "Поиск товара по штрихкоду",
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            item {
                Text(
                    "Пока штрихкод можно ввести вручную. Сканирование камерой добавим позже.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                FreshCookTextField(
                    value = manualCode,
                    onValueChange = { manualCode = it },
                    label = "Штрихкод (GTIN)",
                    placeholder = "8, 12, 13 или 14 цифр",
                    error = code.takeIf { it.isNotEmpty() }?.let(::gtinValidationError),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                if (code.isEmpty()) {
                    Text(
                        "Допустимо 8, 12, 13 или 14 цифр",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                FreshCookButton(
                    text = "Проверить штрихкод",
                    onClick = { onCode(code) },
                    enabled = isValidGtin(code),
                    modifier = Modifier.fillMaxWidth(),
                    style = FreshCookButtonStyle.SECONDARY,
                )
            }
        },
    )
}

@Composable
fun BarcodeResultScreen(
    code: String,
    state: BarcodeLookupState,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onAddProduct: (String, String) -> Unit,
    snackbarHost: @Composable () -> Unit,
) {
    Practice19Frame(
        "Результат поиска",
        "Штрихкод: $code",
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            when (state) {
                BarcodeLookupState.Loading -> {
                    item { FreshCookStatePanel(FreshCookScreenState.LOADING) }
                }

                is BarcodeLookupState.Found -> {
                    item { Text(state.product.name, style = MaterialTheme.typography.titleLarge) }
                    item { Text("Проверь данные и добавь количество в свои запасы") }
                    item {
                        FreshCookButton(
                            "Добавить в запасы",
                            { onAddProduct(code, state.product.name) },
                            Modifier.fillMaxWidth(),
                        )
                    }
                }

                is BarcodeLookupState.Unavailable -> {
                    item { FreshCookStatePanel(FreshCookScreenState.ERROR, description = state.explanation) }
                    item {
                        FreshCookButton("Повторить поиск", onRetry, Modifier.fillMaxWidth())
                    }
                    item {
                        FreshCookButton(
                            "Добавить вручную",
                            { onAddProduct(code, "") },
                            Modifier.fillMaxWidth(),
                            style = FreshCookButtonStyle.SECONDARY,
                        )
                    }
                }
            }
        },
    )
}
