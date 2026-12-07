package com.example.freshcook.presentation.scanner

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.freshcook.domain.common.gtinValidationError
import com.example.freshcook.domain.common.isValidGtin
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookCatalogImage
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
    var showCamera by rememberSaveable { mutableStateOf(false) }
    val code = manualCode.trim()
    if (showCamera) {
        CameraScannerDialog(
            onDismiss = { showCamera = false },
            onCode = {
                manualCode = it
                showCamera = false
            },
        )
    }

    FreshCookScreenFrame(
        "Штрихкод товара",
        "Поиск товара по штрихкоду",
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            item {
                FreshCookButton("Сканировать камерой", { showCamera = true }, Modifier.fillMaxWidth())
                Text(
                    "Или введи штрихкод вручную",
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
    onAddProduct: (String, String, String?) -> Unit,
    snackbarHost: @Composable () -> Unit,
) {
    FreshCookScreenFrame(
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
                    item {
                        FreshCookCatalogImage(
                            imageUrl = state.product.customImageUri ?: state.product.imageUrl,
                            contentDescription = state.product.name,
                            modifier = Modifier.fillMaxWidth().height(170.dp),
                            contentScale = ContentScale.Inside,
                            placeholderTint = MaterialTheme.colorScheme.primary,
                            allowFullscreen = true,
                        )
                    }
                    item { Text(state.product.name, style = MaterialTheme.typography.titleLarge) }
                    item { Text("Проверь данные и добавь количество в свои запасы") }
                    item {
                        FreshCookButton(
                            "Добавить в запасы",
                            { onAddProduct(code, state.product.name, state.product.customImageUri ?: state.product.imageUrl) },
                            Modifier.fillMaxWidth(),
                        )
                    }
                }

                is BarcodeLookupState.Unavailable -> {
                    item {
                        FreshCookStatePanel(
                            FreshCookScreenState.ERROR,
                            title = if (state.notFound) "Товар не найден" else "Не удалось выполнить поиск",
                            description = state.explanation,
                        )
                    }
                    if (!state.notFound) {
                        item { FreshCookButton("Повторить поиск", onRetry, Modifier.fillMaxWidth()) }
                    }
                    item {
                        FreshCookButton(
                            "Добавить вручную",
                            { onAddProduct(code, "", null) },
                            Modifier.fillMaxWidth(),
                            style = FreshCookButtonStyle.SECONDARY,
                        )
                    }
                }
            }
        },
    )
}
