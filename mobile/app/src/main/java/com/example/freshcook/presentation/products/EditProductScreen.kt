package com.example.freshcook.presentation.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.freshcook.domain.common.gtinValidationError
import com.example.freshcook.domain.model.BuiltInProductCategories
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.media.PhotoEditorField
import com.example.freshcook.presentation.media.rememberPhotoEditor
import com.example.freshcook.presentation.scanner.CameraScannerDialog
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookTextField
import com.example.freshcook.presentation.ui.components.FreshCookUnitSelector
import java.time.format.DateTimeFormatter

@Composable
fun EditProductScreen(
    entry: StockEntry,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onSave: (String, String, MeasurementUnit, String, String, Boolean, String?, String, String?) -> Unit,
    saving: Boolean,
    errors: Map<String, String>,
    snackbarHost: @Composable () -> Unit,
) {
    val photo = rememberPhotoEditor(entry.product.id, entry.product.customImageUri)
    val units =
        mapOf(
            "шт." to MeasurementUnit.PIECE,
            "г" to MeasurementUnit.GRAM,
            "кг" to MeasurementUnit.KILOGRAM,
            "мл" to MeasurementUnit.MILLILITER,
            "л" to MeasurementUnit.LITER,
        )
    val storage = mapOf("Холодильник" to "fridge", "Морозилка" to "freezer", "Кладовая" to "pantry")
    val initialUnit = units.entries.firstOrNull { it.value == entry.batch.unit }?.key ?: "шт."
    val initialStorage = storage.entries.firstOrNull { it.value == entry.batch.storageZoneId }?.key ?: "Холодильник"
    var name by rememberSaveable(entry.batch.id) { mutableStateOf(entry.product.name) }
    var gtin by rememberSaveable(entry.batch.id) { mutableStateOf(entry.product.gtin.orEmpty()) }
    var showCamera by rememberSaveable(entry.batch.id) { mutableStateOf(false) }
    var submittedGtin by rememberSaveable(entry.batch.id) { mutableStateOf<String?>(null) }
    val gtinError =
        gtin.takeIf { it.isNotBlank() }?.let { gtinValidationError(it.trim()) }
            ?: errors["gtin"]?.takeIf { submittedGtin == gtin }
    var quantity by rememberSaveable(entry.batch.id) {
        mutableStateOf(
            entry.batch.quantity
                .stripTrailingZeros()
                .toPlainString(),
        )
    }
    var unit by rememberSaveable(entry.batch.id) { mutableStateOf(initialUnit) }
    var storageLabel by rememberSaveable(entry.batch.id) { mutableStateOf(initialStorage) }
    var categoryLabel by rememberSaveable(entry.batch.id) {
        mutableStateOf(BuiltInProductCategories.nameOf(entry.product.categoryId))
    }
    var expiry by rememberSaveable(entry.batch.id) {
        mutableStateOf(
            entry.batch.expiryDate
                ?.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                .orEmpty(),
        )
    }
    var withoutExpiry by rememberSaveable(entry.batch.id) {
        mutableStateOf(entry.batch.expiryDate == null)
    }
    if (showCamera) {
        CameraScannerDialog({ showCamera = false }, {
            gtin = it
            submittedGtin = null
            showCamera = false
        })
    }
    FreshCookScreenFrame(
        "Изменить продукт",
        "Редактирование партии и карточки товара",
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            item { PhotoEditorField(photo, fallbackImage = entry.product.imageUrl, enabled = !saving) }
            item {
                FreshCookTextField(
                    name,
                    { name = it },
                    "Название продукта",
                    error = errors["name"],
                    singleLine = false,
                    maxLines = 4,
                )
            }
            item {
                FreshCookTextField(
                    value = gtin,
                    onValueChange = {
                        gtin = it
                        submittedGtin = null
                    },
                    label = "Штрихкод (необязательно)",
                    placeholder = "8, 12, 13 или 14 цифр",
                    error = gtinError,
                    enabled = !saving,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                Text(
                    "Штрихкод относится ко всем партиям этой карточки. Чтобы удалить его, очисти поле.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                FreshCookButton("Сканировать штрихкод", {
                    showCamera = true
                }, Modifier.fillMaxWidth(), enabled = !saving, style = FreshCookButtonStyle.SECONDARY)
            }
            item {
                FreshCookTextField(
                    quantity,
                    { quantity = it },
                    "Количество",
                    error = errors["quantity"],
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
            item { FreshCookUnitSelector(unit, { unit = it }, units = units.keys.toList(), label = "Единица измерения") }
            item {
                FreshCookUnitSelector(
                    categoryLabel,
                    { categoryLabel = it },
                    units = listOf("Без категории") + BuiltInProductCategories.entries.map { it.name },
                    label = "Категория",
                )
            }
            item {
                FreshCookUnitSelector(
                    storageLabel,
                    { storageLabel = it },
                    units = storage.keys.toList(),
                    label = "Место хранения",
                )
            }
            item {
                FreshCookTextField(
                    expiry,
                    { expiry = it },
                    "Срок годности (ДД.ММ.ГГГГ)",
                    enabled = !withoutExpiry,
                    error = errors["expiry"],
                )
            }
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Checkbox(withoutExpiry, onCheckedChange = { withoutExpiry = it })
                    Text("Срок неизвестен — подтверждаю пригодность", style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                FreshCookButton("Сохранить изменения", onClick = {
                    submittedGtin = gtin
                    onSave(
                        name,
                        quantity,
                        units.getValue(unit),
                        storage.getValue(storageLabel),
                        expiry,
                        withoutExpiry,
                        BuiltInProductCategories.entries.firstOrNull { it.name == categoryLabel }?.id,
                        gtin,
                        photo.imageUri,
                    )
                }, modifier = Modifier.fillMaxWidth(), enabled = !photo.busy, isLoading = saving)
            }
        },
    )
}
