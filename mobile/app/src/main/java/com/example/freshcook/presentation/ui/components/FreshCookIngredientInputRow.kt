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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

/** Строка ингредиента: название + два поля количества из общей дизайн-системы. */
@Composable
fun FreshCookIngredientInputRow(
    name: String,
    onNameChange: (String) -> Unit,
    quantity: String,
    onQuantityChange: (String) -> Unit,
    unit: String,
    onUnitChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    units: List<String> = listOf("г", "кг", "мл", "л", "шт."),
    enabled: Boolean = true,
    quantityError: String? = null,
    onRemove: (() -> Unit)? = null,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1.7f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                FreshCookQuantityLabel("Название продукта")
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    singleLine = true,
                    enabled = enabled,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions =
                        KeyboardActions(onDone = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = MaterialTheme.typography.bodyMedium,
                )
            }
            FreshCookQuantityInput(
                quantity = quantity,
                onQuantityChange = onQuantityChange,
                modifier = Modifier.weight(1f),
                enabled = enabled,
                error = quantityError,
                showSupportingText = false,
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
            // Ошибка под всей строкой: не разбивается на буквы в узком поле.
            FreshCookFieldError(text = quantityError, modifier = Modifier.padding(start = 4.dp))
        }
        if (onRemove != null) {
            FreshCookRemoveFieldAction("Удалить ингредиент", onRemove, enabled = enabled)
        }
    }
}

/** Второстепенное действие удаления элемента редактируемого списка. */
@Composable
fun FreshCookRemoveFieldAction(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        TextButton(onClick = onClick, enabled = enabled) {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = if (enabled) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            )
        }
    }
}
