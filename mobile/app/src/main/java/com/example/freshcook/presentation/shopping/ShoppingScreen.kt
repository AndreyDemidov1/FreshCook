package com.example.freshcook.presentation.shopping

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.ShoppingSource
import com.example.freshcook.presentation.common.FreshCookAdaptiveScaffold
import com.example.freshcook.presentation.common.dismissKeyboardOnTap
import com.example.freshcook.presentation.ui.components.FreshCookBottomNavigation
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookDialog
import com.example.freshcook.presentation.ui.components.FreshCookScreenState
import com.example.freshcook.presentation.ui.components.FreshCookShoppingItemRow
import com.example.freshcook.presentation.ui.components.FreshCookStatePanel
import com.example.freshcook.presentation.ui.components.FreshCookTab
import com.example.freshcook.presentation.ui.components.FreshCookTextField
import com.example.freshcook.presentation.ui.components.FreshCookTopAppBar
import com.example.freshcook.presentation.ui.components.FreshCookUnitSelector

/** Renders the shopping screen from the supplied state and event callbacks. */
@Composable
fun ShoppingScreen(
    state: ShoppingUiState,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onProfileClick: () -> Unit,
    onTabSelected: (FreshCookTab) -> Unit,
    onAddManual: (String, String, MeasurementUnit) -> Unit,
    onCheckedChange: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit,
    onRefreshGenerated: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {},
) {
    val texts = LocalResources.current
    var showManualDialog by rememberSaveable { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Pair<String, String>?>(null) }
    FreshCookAdaptiveScaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = snackbarHost,
        topBar = {
            FreshCookTopAppBar(
                title = texts.getString(R.string.shopping_list),
                subtitle = texts.getString(R.string.pokupki_na_segodnya),
                darkTheme = darkTheme,
                onThemeChange = onThemeChange,
                onProfileClick = onProfileClick,
            )
        },
        bottomBar = {
            FreshCookBottomNavigation(
                selectedTab = FreshCookTab.SHOPPING,
                enabledTabs = FreshCookTab.entries.toSet(),
                onTabSelected = onTabSelected,
            )
        },
    ) { padding ->
        val generated = state.items.filter { it.source == ShoppingSource.GENERATED }
        val manual = state.items.filter { it.source == ShoppingSource.MANUAL }
        LazyColumn(
            modifier = Modifier.fillMaxSize().dismissKeyboardOnTap().padding(padding),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.loading) {
                item(key = "loading") {
                    FreshCookStatePanel(state = FreshCookScreenState.LOADING, title = texts.getString(R.string.zagruzhaem_pokupki))
                }
            } else if (state.error != null) {
                item(key = "error") {
                    FreshCookStatePanel(state = FreshCookScreenState.ERROR, description = state.error)
                }
            } else if (state.items.isEmpty()) {
                item(key = "empty") {
                    FreshCookStatePanel(
                        state = FreshCookScreenState.EMPTY,
                        title = texts.getString(R.string.spisok_pokupok_pust),
                        description = texts.getString(R.string.dobav_tovar_vruchnuyu_ili),
                    )
                }
            }
            if (generated.isNotEmpty()) {
                item(key = "generated-header") { ShoppingHeading(texts.getString(R.string.iz_vybrannykh_retseptov)) }
                items(generated, key = { "generated-${it.id}" }) { item ->
                    FreshCookShoppingItemRow(
                        name = item.name,
                        quantityText = formatShoppingQuantity(item),
                        checked = item.checked,
                        isManual = false,
                        onCheckedChange = { checked -> onCheckedChange(item.id, checked) },
                        checkboxEnabled = !state.busy && item.id !in state.pendingChecks,
                    )
                }
                item(key = "generated-caption") {
                    Text(
                        texts.getString(R.string.pozitsii_iz_plana_mozhno),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (manual.isNotEmpty()) {
                item(key = "manual-header") { ShoppingHeading(texts.getString(R.string.dobavleno_vruchnuyu)) }
                items(manual, key = { "manual-${it.id}" }) { item ->
                    FreshCookShoppingItemRow(
                        name = item.name,
                        quantityText = formatShoppingQuantity(item),
                        checked = item.checked,
                        isManual = true,
                        checkboxEnabled = !state.busy && item.id !in state.pendingChecks,
                        onCheckedChange = { checked -> onCheckedChange(item.id, checked) },
                        onDelete = { pendingDelete = item.id to item.name },
                    )
                }
            }
            item(key = "manual-add") {
                FreshCookButton(
                    text = texts.getString(R.string.dobavit_vruchnuyu),
                    onClick = { showManualDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.busy,
                )
            }
            item(key = "generated-refresh") {
                FreshCookButton(
                    text = texts.getString(R.string.obnovit_iz_plana_prigotovleniya),
                    onClick = onRefreshGenerated,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.busy,
                    style = com.example.freshcook.presentation.ui.components.FreshCookButtonStyle.SECONDARY,
                )
            }
        }
    }
    if (showManualDialog) {
        ManualShoppingDialog(
            onDismiss = { showManualDialog = false },
            onConfirm = { name, amount, unit ->
                onAddManual(name, amount, unit)
                showManualDialog = false
            },
        )
    }
    pendingDelete?.let { (id, name) ->
        FreshCookDialog(
            title = texts.getString(R.string.udalit_pokupku),
            confirmText = texts.getString(R.string.delete),
            onDismiss = { pendingDelete = null },
            onConfirm = {
                pendingDelete = null
                onDelete(id)
            },
        ) {
            Text(
                texts.getString(R.string.udalit_iz_spiska_pokupok, name),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ShoppingHeading(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

/** Проверяем оба поля явно, а не скрываем ошибку отключённой кнопкой. */
@Composable
private fun ManualShoppingDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, MeasurementUnit) -> Unit,
) {
    val texts = LocalResources.current
    var name by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("1") }
    var unit by rememberSaveable { mutableStateOf(MeasurementUnit.PIECE) }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val selectableUnits =
        listOf(
            MeasurementUnit.PIECE to "шт.",
            MeasurementUnit.GRAM to "г",
            MeasurementUnit.KILOGRAM to "кг",
            MeasurementUnit.MILLILITER to "мл",
            MeasurementUnit.LITER to "л",
        )
    val validation = validateManualShoppingInput(name, amount)
    val nameError = validation.nameError.takeIf { submitted || name.isNotEmpty() }
    val amountError = validation.amountError.takeIf { submitted || amount.isNotEmpty() }

    FreshCookDialog(
        title = texts.getString(R.string.dobavit_pokupku),
        confirmText = texts.getString(R.string.add),
        onDismiss = onDismiss,
        onConfirm = {
            submitted = true
            if (validation.isValid) onConfirm(name.trim(), amount.trim(), unit)
        },
    ) {
        Column(
            modifier = Modifier.dismissKeyboardOnTap(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FreshCookTextField(
                value = name,
                onValueChange = { name = it },
                label = texts.getString(R.string.product),
                placeholder = texts.getString(R.string.product_name),
                error = nameError,
            )
            val amountField: @Composable (Modifier) -> Unit = { fieldModifier ->
                FreshCookTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = texts.getString(R.string.quantity),
                    modifier = fieldModifier,
                    placeholder = texts.getString(R.string.naprimer_ili),
                    error = amountError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
            val unitField: @Composable (Modifier) -> Unit = { fieldModifier ->
                FreshCookUnitSelector(
                    unit = selectableUnits.first { it.first == unit }.second,
                    onUnitChange = { label -> unit = selectableUnits.first { it.second == label }.first },
                    units = selectableUnits.map { it.second },
                    label = texts.getString(R.string.measurement_unit),
                    modifier = fieldModifier,
                )
            }
            val largeText = LocalDensity.current.fontScale >= 1.3f
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth >= 340.dp && !largeText) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        amountField(Modifier.weight(1f))
                        unitField(Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        amountField(Modifier.fillMaxWidth())
                        unitField(Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}
