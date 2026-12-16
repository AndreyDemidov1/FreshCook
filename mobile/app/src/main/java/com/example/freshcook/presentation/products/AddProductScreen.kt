package com.example.freshcook.presentation.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.domain.model.BuiltInProductCategories
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.media.PhotoEditorField
import com.example.freshcook.presentation.media.rememberPhotoEditor
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookTab
import com.example.freshcook.presentation.ui.components.FreshCookTextField
import com.example.freshcook.presentation.ui.components.FreshCookUnitSelector

/** Renders the add product screen from the supplied state and event callbacks. */
@Composable
fun AddProductScreen(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onProfileClick: () -> Unit,
    onTabSelected: (FreshCookTab) -> Unit,
    onSave: (String, String, MeasurementUnit, String, String, String, Boolean, String?, String?) -> Unit,
    saving: Boolean,
    errors: Map<String, String>,
    snackbarHost: @Composable () -> Unit,
    initialGtin: String = "",
    initialName: String = "",
    onScanClick: () -> Unit = {},
    catalogImage: String? = null,
) {
    val texts = LocalResources.current
    val photo = rememberPhotoEditor("new-product", null)
    var name by rememberSaveable { mutableStateOf(initialName) }
    var lastScannedName by rememberSaveable { mutableStateOf(initialName) }
    LaunchedEffect(initialName) {
        if (initialName != lastScannedName) {
            if (initialName.isNotBlank()) name = initialName
            lastScannedName = initialName
        }
    }
    var quantity by rememberSaveable { mutableStateOf("1") }
    var unitLabel by rememberSaveable { mutableStateOf("шт.") }
    var storageLabel by rememberSaveable { mutableStateOf("Холодильник") }
    var expiry by rememberSaveable { mutableStateOf("") }
    var categoryLabel by rememberSaveable { mutableStateOf("Другое") }
    var withoutExpiry by rememberSaveable { mutableStateOf(false) }
    val units =
        mapOf(
            "шт." to MeasurementUnit.PIECE,
            "г" to MeasurementUnit.GRAM,
            "кг" to MeasurementUnit.KILOGRAM,
            "мл" to MeasurementUnit.MILLILITER,
            "л" to MeasurementUnit.LITER,
        )
    val storage = mapOf("Холодильник" to "fridge", "Морозилка" to "freezer", "Кладовая" to "pantry")
    FreshCookScreenFrame(
        texts.getString(R.string.add_product),
        texts.getString(R.string.sokhrani_produkt_v_lokalnye),
        darkTheme,
        onThemeChange,
        onBack,
        selectedTab = FreshCookTab.PRODUCTS,
        onTabSelected = onTabSelected,
        onProfileClick = onProfileClick,
        snackbarHost = snackbarHost,
        content = {
            item { PhotoEditorField(photo, fallbackImage = catalogImage, enabled = !saving) }
            item {
                FreshCookTextField(
                    name,
                    { name = it },
                    texts.getString(R.string.product_name),
                    placeholder = texts.getString(R.string.naprimer_moloko),
                    error = errors["name"],
                    singleLine = false,
                    maxLines = 4,
                )
            }
            item {
                FreshCookTextField(
                    quantity,
                    { quantity = it },
                    texts.getString(R.string.quantity),
                    error = errors["quantity"],
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
            item {
                FreshCookUnitSelector(
                    unitLabel,
                    { unitLabel = it },
                    units = units.keys.toList(),
                    label = texts.getString(R.string.measurement_unit),
                )
            }
            item {
                FreshCookUnitSelector(
                    categoryLabel,
                    { categoryLabel = it },
                    units = BuiltInProductCategories.entries.map { it.name },
                    label = texts.getString(R.string.category),
                )
            }
            item {
                FreshCookUnitSelector(
                    storageLabel,
                    { storageLabel = it },
                    units = storage.keys.toList(),
                    label = texts.getString(R.string.storage_place),
                )
            }
            item {
                FreshCookTextField(
                    expiry,
                    { expiry = it },
                    texts.getString(R.string.srok_godnosti_dd_mm),
                    enabled = !withoutExpiry,
                    placeholder = "31.12.2026",
                    error = errors["expiry"],
                )
            }
            item {
                Row(
                    modifier =
                        Modifier.fillMaxWidth().toggleable(
                            value = withoutExpiry,
                            role = Role.Checkbox,
                            onValueChange = { withoutExpiry = it },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Checkbox(checked = withoutExpiry, onCheckedChange = null)
                    Text(texts.getString(R.string.srok_neizvesten_podtverzhdayu_prigodnost), style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (initialGtin.isNotBlank()) {
                item { Text(texts.getString(R.string.shtrikhkod, initialGtin), style = MaterialTheme.typography.bodyMedium) }
            }
            item {
                FreshCookButton(
                    texts.getString(R.string.skanirovat_ili_vvesti_shtrikhkod),
                    onScanClick,
                    Modifier.fillMaxWidth(),
                    enabled = !saving && !photo.busy,
                    style = com.example.freshcook.presentation.ui.components.FreshCookButtonStyle.SECONDARY,
                )
            }
            item {
                Text(
                    texts.getString(R.string.produkt_i_partiya_sokhranyayutsya),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                FreshCookButton(texts.getString(R.string.save_product), {
                    onSave(
                        name,
                        quantity,
                        units.getValue(unitLabel),
                        storage.getValue(storageLabel),
                        expiry,
                        initialGtin,
                        withoutExpiry,
                        BuiltInProductCategories.entries.firstOrNull { it.name == categoryLabel }?.id,
                        photo.imageUri,
                    )
                }, Modifier.fillMaxWidth(), enabled = !photo.busy, isLoading = saving)
            }
        },
    )
}
