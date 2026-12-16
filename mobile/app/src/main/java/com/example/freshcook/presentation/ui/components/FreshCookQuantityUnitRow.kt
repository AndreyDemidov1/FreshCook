package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.freshcook.R

/** При добавлении продукта: число и единица в одной строке, как в редакторе рецепта. */
@Composable
fun FreshCookQuantityUnitRow(
    quantity: String,
    onQuantityChange: (String) -> Unit,
    unit: String,
    onUnitChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    units: List<String> = listOf("г", "кг", "мл", "л", "шт."),
    enabled: Boolean = true,
    quantityError: String? = null,
) {
    val texts = LocalResources.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            FreshCookQuantityInput(
                quantity = quantity,
                onQuantityChange = onQuantityChange,
                modifier = Modifier.weight(1.7f),
                enabled = enabled,
                error = quantityError,
                showSupportingText = false,
                placeholder = texts.getString(R.string.naprimer),
            )
            FreshCookUnitSelector(
                unit = unit,
                onUnitChange = onUnitChange,
                modifier = Modifier.weight(1f),
                units = units,
                enabled = enabled,
            )
        }
        if (!quantityError.isNullOrBlank()) {
            FreshCookFieldError(
                text = quantityError,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
    }
}

/** Одно числовое поле, общее для продуктов и ингредиентов. */
@Composable
internal fun FreshCookQuantityInput(
    quantity: String,
    onQuantityChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    error: String? = null,
    showSupportingText: Boolean = true,
    placeholder: String? = null,
) {
    val texts = LocalResources.current
    val hasError = !error.isNullOrBlank()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        FreshCookQuantityLabel(texts.getString(R.string.quantity))
        OutlinedTextField(
            value = quantity,
            onValueChange = { input ->
                if (isValidQuantityText(input)) onQuantityChange(input)
            },
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = texts.getString(R.string.quantity) },
            placeholder = placeholder?.let { hint -> { Text(hint) } },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
            keyboardActions =
                KeyboardActions(onDone = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }),
            supportingText =
                if (showSupportingText) {
                    error?.takeIf { it.isNotBlank() }?.let { message -> { Text(message) } }
                } else {
                    null
                },
            isError = hasError,
            shape = RoundedCornerShape(12.dp),
            textStyle = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** Renders the field error component using the supplied values and callbacks. */
@Composable
internal fun FreshCookFieldError(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
    )
}

/** Допускаются целые/дробные неотрицательные значения: 2, 1.5, 1,5. */
private fun isValidQuantityText(value: String): Boolean {
    if (value.isEmpty()) return true
    var separatorSeen = false
    for (char in value) {
        when {
            char in '0'..'9' -> Unit
            (char == '.' || char == ',') && !separatorSeen -> separatorSeen = true
            else -> return false
        }
    }
    return true
}
