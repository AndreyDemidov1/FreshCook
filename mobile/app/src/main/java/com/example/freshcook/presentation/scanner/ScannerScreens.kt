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
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.domain.common.gtinValidationError
import com.example.freshcook.domain.common.isValidGtin
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookCatalogImage
import com.example.freshcook.presentation.ui.components.FreshCookScreenState
import com.example.freshcook.presentation.ui.components.FreshCookStatePanel
import com.example.freshcook.presentation.ui.components.FreshCookTextField

/** Renders the barcode scanner screen from the supplied state and event callbacks. */
@Composable
fun BarcodeScannerScreen(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onCode: (String) -> Unit,
    snackbarHost: @Composable () -> Unit,
) {
    val texts = LocalResources.current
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
        texts.getString(R.string.shtrikhkod_tovara),
        texts.getString(R.string.poisk_tovara_po_shtrikhkodu),
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            item {
                FreshCookButton(texts.getString(R.string.skanirovat_kameroy), { showCamera = true }, Modifier.fillMaxWidth())
                Text(
                    texts.getString(R.string.ili_vvedi_shtrikhkod_vruchnuyu),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                FreshCookTextField(
                    value = manualCode,
                    onValueChange = { manualCode = it },
                    label = texts.getString(R.string.shtrikhkod_gtin),
                    placeholder = texts.getString(R.string.ili_tsifr),
                    error = code.takeIf { it.isNotEmpty() }?.let(::gtinValidationError),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                if (code.isEmpty()) {
                    Text(
                        texts.getString(R.string.dopustimo_ili_tsifr),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                FreshCookButton(
                    text = texts.getString(R.string.proverit_shtrikhkod),
                    onClick = { onCode(code) },
                    enabled = isValidGtin(code),
                    modifier = Modifier.fillMaxWidth(),
                    style = FreshCookButtonStyle.SECONDARY,
                )
            }
        },
    )
}

/** Renders the barcode result screen from the supplied state and event callbacks. */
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
    val texts = LocalResources.current
    FreshCookScreenFrame(
        texts.getString(R.string.rezultat_poiska),
        texts.getString(R.string.shtrikhkod, code),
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
                    item { Text(texts.getString(R.string.prover_dannye_i_dobav)) }
                    item {
                        FreshCookButton(
                            texts.getString(R.string.dobavit_v_zapasy),
                            { onAddProduct(code, state.product.name, state.product.customImageUri ?: state.product.imageUrl) },
                            Modifier.fillMaxWidth(),
                        )
                    }
                }

                is BarcodeLookupState.Unavailable -> {
                    item {
                        FreshCookStatePanel(
                            FreshCookScreenState.ERROR,
                            title =
                                if (state.notFound) {
                                    texts.getString(R.string.tovar_ne_nayden)
                                } else {
                                    texts.getString(R.string.ne_udalos_vypolnit_poisk)
                                },
                            description = state.explanation,
                        )
                    }
                    if (!state.notFound) {
                        item { FreshCookButton(texts.getString(R.string.povtorit_poisk), onRetry, Modifier.fillMaxWidth()) }
                    }
                    item {
                        FreshCookButton(
                            texts.getString(R.string.dobavit_vruchnuyu),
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
