package com.example.freshcook.presentation.shopping

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.ShoppingSource
import com.example.freshcook.presentation.common.dismissKeyboardOnTap
import com.example.freshcook.presentation.common.unitLabel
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
    var showManualDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Pair<String, String>?>(null) }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = snackbarHost,
        topBar = {
            FreshCookTopAppBar(
                title = "Список покупок",
                subtitle = "Покупки на сегодня",
                darkTheme = darkTheme,
                onThemeChange = onThemeChange,
                onProfileClick = onProfileClick,
            )
        },
        bottomBar = {
            FreshCookBottomNavigation(
                selectedTab = FreshCookTab.SHOPPING,
                enabledTabs = setOf(FreshCookTab.PRODUCTS, FreshCookTab.RECIPES, FreshCookTab.SHOPPING),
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
                    FreshCookStatePanel(state = FreshCookScreenState.LOADING, title = "Загружаем покупки")
                }
            } else if (state.error != null) {
                item(key = "error") {
                    FreshCookStatePanel(state = FreshCookScreenState.ERROR, description = state.error)
                }
            } else if (state.items.isEmpty()) {
                item(key = "empty") {
                    FreshCookStatePanel(
                        state = FreshCookScreenState.EMPTY,
                        title = "Список покупок пуст",
                        description = "Добавь товар вручную или выбери рецепты для приготовления",
                    )
                }
            }
            if (generated.isNotEmpty()) {
                item(key = "generated-header") { ShoppingHeading("Из выбранных рецептов") }
                items(generated, key = { "generated-${it.id}" }) { item ->
                    FreshCookShoppingItemRow(
                        name = item.name,
                        quantityText = "${item.quantity.stripTrailingZeros().toPlainString()} ${item.unit.unitLabel()}",
                        checked = item.checked,
                        isManual = false,
                        onCheckedChange = { checked -> onCheckedChange(item.id, checked) },
                        checkboxEnabled = !state.busy,
                    )
                }
                item(key = "generated-caption") {
                    Text(
                        "Позиции из плана можно отмечать купленными; их состав меняется вместе с рецептом",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (manual.isNotEmpty()) {
                item(key = "manual-header") { ShoppingHeading("Добавлено вручную") }
                items(manual, key = { "manual-${it.id}" }) { item ->
                    FreshCookShoppingItemRow(
                        name = item.name,
                        quantityText = "${item.quantity.stripTrailingZeros().toPlainString()} ${item.unit.unitLabel()}",
                        checked = item.checked,
                        isManual = true,
                        checkboxEnabled = !state.busy,
                        onCheckedChange = { checked -> onCheckedChange(item.id, checked) },
                        onDelete = { pendingDelete = item.id to item.name },
                    )
                }
            }
            item(key = "manual-add") {
                FreshCookButton(
                    text = "Добавить вручную",
                    onClick = { showManualDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.busy,
                )
            }
            item(key = "generated-refresh") {
                FreshCookButton(
                    text = "Обновить из плана приготовления",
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
            title = "Удалить покупку?",
            confirmText = "Удалить",
            onDismiss = { pendingDelete = null },
            onConfirm = {
                pendingDelete = null
                onDelete(id)
            },
        ) {
            Text(
                "Удалить «$name» из списка покупок? Это действие нельзя отменить.",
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
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf(MeasurementUnit.PIECE) }
    var submitted by remember { mutableStateOf(false) }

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
        title = "Добавить покупку",
        confirmText = "Добавить",
        onDismiss = onDismiss,
        onConfirm = {
            submitted = true
            if (validation.isValid) onConfirm(name.trim(), amount.trim(), unit)
        },
    ) {
        Column(
            modifier = Modifier.dismissKeyboardOnTap().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FreshCookTextField(
                value = name,
                onValueChange = { name = it },
                label = "Продукт",
                placeholder = "Название продукта",
                error = nameError,
            )
            FreshCookTextField(
                value = amount,
                onValueChange = { amount = it },
                label = "Количество",
                placeholder = "Например, 2 или 1,5",
                error = amountError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            FreshCookUnitSelector(
                unit = selectableUnits.first { it.first == unit }.second,
                onUnitChange = { label -> unit = selectableUnits.first { it.second == label }.first },
                units = selectableUnits.map { it.second },
                label = "Единица измерения",
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
