package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.freshcook.R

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
    val texts = LocalResources.current
    val largeText = LocalDensity.current.fontScale >= 1.3f
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth < 340.dp || largeText) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    IngredientNameInput(name, onNameChange, enabled, Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FreshCookQuantityInput(
                            quantity,
                            onQuantityChange,
                            Modifier.weight(1.7f),
                            enabled,
                            quantityError,
                            showSupportingText = false,
                        )
                        FreshCookUnitSelector(unit, onUnitChange, Modifier.weight(1f), units, enabled)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    IngredientNameInput(name, onNameChange, enabled, Modifier.weight(1.7f))
                    FreshCookQuantityInput(
                        quantity = quantity,
                        onQuantityChange = onQuantityChange,
                        modifier = Modifier.weight(1f),
                        enabled = enabled,
                        error = quantityError,
                        showSupportingText = false,
                    )
                    FreshCookUnitSelector(unit, onUnitChange, Modifier.weight(1f), units, enabled)
                }
            }
        }
        if (!quantityError.isNullOrBlank()) {
            // Ошибка под всей строкой: не разбивается на буквы в узком поле.
            FreshCookFieldError(text = quantityError, modifier = Modifier.padding(start = 4.dp))
        }
        if (onRemove != null) {
            FreshCookRemoveFieldAction(texts.getString(R.string.udalit_ingredient_2), onRemove, enabled = enabled)
        }
    }
}

@Composable
private fun IngredientNameInput(
    name: String,
    onNameChange: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val label = LocalResources.current.getString(R.string.product_name)
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        FreshCookQuantityLabel(label)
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
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
            shape = RoundedCornerShape(12.dp),
            textStyle = MaterialTheme.typography.bodyMedium,
        )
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
