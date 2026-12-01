package com.example.freshcook.presentation.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.domain.model.BuiltInProductCategories
import com.example.freshcook.presentation.common.dismissKeyboardOnTap
import com.example.freshcook.presentation.ui.components.FreshCookBottomNavigation
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookCategoryChip
import com.example.freshcook.presentation.ui.components.FreshCookInfoBanner
import com.example.freshcook.presentation.ui.components.FreshCookProductCard
import com.example.freshcook.presentation.ui.components.FreshCookScreenState
import com.example.freshcook.presentation.ui.components.FreshCookStatePanel
import com.example.freshcook.presentation.ui.components.FreshCookTab
import com.example.freshcook.presentation.ui.components.FreshCookTextField
import com.example.freshcook.presentation.ui.components.FreshCookTopAppBar
import com.example.freshcook.presentation.ui.components.FreshnessStatus

/** Экран использует только состояние ViewModel. Вызовов Room или Retrofit здесь нет. */
@Composable
fun ProductsScreen(
    uiState: ProductsUiState,
    darkTheme: Boolean,
    showAll: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onShowAll: () -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onAddProduct: () -> Unit,
    onProductClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    onTabSelected: (FreshCookTab) -> Unit = {},
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {},
    selectedCategoryId: String? = null,
    onShowCategories: () -> Unit = {},
    onCategoryClick: (String) -> Unit = {},
) {
    var category by rememberSaveable(selectedCategoryId) { mutableStateOf(selectedCategoryId.orEmpty()) }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = snackbarHost,
        topBar = {
            FreshCookTopAppBar(
                title =
                    if (showAll && category.isNotBlank()) {
                        BuiltInProductCategories.nameOf(category)
                    } else if (showAll) {
                        "Все продукты"
                    } else {
                        "Мои продукты"
                    },
                subtitle =
                    when {
                        showAll -> "Продукты, сохранённые на устройстве"
                        uiState == ProductsUiState.Empty -> "Список пока пуст"
                        else -> "Все запасы под рукой"
                    },
                darkTheme = darkTheme,
                onThemeChange = onThemeChange,
                onBackClick = if (showAll) onBack else null,
                showProfileAction = !showAll,
                onProfileClick = if (showAll) null else onProfileClick,
            )
        },
        bottomBar = {
            FreshCookBottomNavigation(
                selectedTab = FreshCookTab.PRODUCTS,
                enabledTabs = FreshCookTab.entries.toSet(),
                onTabSelected = { tab ->
                    if (tab == FreshCookTab.PRODUCTS) {
                        if (showAll) onBack()
                    } else {
                        onTabSelected(tab)
                    }
                },
            )
        },
    ) { padding ->
        when (uiState) {
            ProductsUiState.Loading -> {
                StateContent(
                    state = FreshCookScreenState.LOADING,
                    title = "Загружаем продукты",
                    description = "Читаем сохранённые запасы",
                    padding = padding,
                )
            }

            ProductsUiState.Empty -> {
                EmptyProductsContent(
                    padding = padding,
                    onAddProduct = onAddProduct,
                )
            }

            is ProductsUiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 22.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    FreshCookStatePanel(
                        state = FreshCookScreenState.ERROR,
                        title = "Не удалось прочитать продукты",
                        description = uiState.message,
                    )
                    FreshCookButton(text = "Повторить", onClick = onRetry, modifier = Modifier.fillMaxWidth())
                }
            }

            is ProductsUiState.Content -> {
                ProductsContent(
                    uiState,
                    showAll,
                    onShowAll,
                    onAddProduct,
                    onProductClick,
                    padding,
                    category,
                    { category = it },
                    onShowCategories,
                    onCategoryClick,
                )
            }
        }
    }
}

@Composable
private fun EmptyProductsContent(
    padding: PaddingValues,
    onAddProduct: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 22.dp)
                .padding(top = 40.dp),
    ) {
        FreshCookStatePanel(state = FreshCookScreenState.EMPTY)
        Spacer(modifier = Modifier.height(46.dp))
        FreshCookButton(
            text = "Добавить продукт",
            onClick = onAddProduct,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun StateContent(
    state: FreshCookScreenState,
    title: String,
    description: String,
    padding: PaddingValues,
) {
    Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 22.dp, vertical = 16.dp)) {
        FreshCookStatePanel(state = state, title = title, description = description)
    }
}

@Composable
private fun ProductsContent(
    state: ProductsUiState.Content,
    showAll: Boolean,
    onShowAll: () -> Unit,
    onAddProduct: () -> Unit,
    onProductClick: (String) -> Unit,
    padding: PaddingValues,
    category: String,
    onCategoryChange: (String) -> Unit,
    onShowCategories: () -> Unit,
    onCategoryClick: (String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("Все") }
    val filteredProducts =
        if (showAll) {
            state.products.filter { product ->
                (category.isBlank() || product.categoryId == category) &&
                    product.name.contains(query.trim(), ignoreCase = true) &&
                    (
                        filter == "Все" || (filter == "Скоро" && product.status == FreshnessStatus.EXPIRING) ||
                            (filter == "Просрочено" && product.status == FreshnessStatus.EXPIRED)
                    )
            }
        } else {
            state.products
        }
    val attention =
        state.products.filter { it.status == FreshnessStatus.EXPIRED || it.status == FreshnessStatus.EXPIRING }
    val otherProducts = state.products.filterNot { it in attention }
    val visible = if (showAll) filteredProducts else otherProducts.take(4)
    LazyColumn(
        modifier = Modifier.fillMaxSize().dismissKeyboardOnTap().padding(padding),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        if (showAll) {
            item(key = "filters") {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    FreshCookTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = "",
                        placeholder = "Поиск по названию продукта",
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_search),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        items(listOf("Все", "Скоро", "Просрочено").size) { index ->
                            val option = listOf("Все", "Скоро", "Просрочено")[index]
                            FreshCookCategoryChip(option, filter == option, { filter = option })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        item { FreshCookCategoryChip("Все категории", category.isEmpty(), { onCategoryChange("") }) }
                        items(BuiltInProductCategories.entries.size) { index ->
                            val item = BuiltInProductCategories.entries[index]
                            FreshCookCategoryChip(item.name, category == item.id, { onCategoryChange(item.id) })
                        }
                    }
                    FreshCookButton(
                        text = "Категории продуктов",
                        onClick = onShowCategories,
                        modifier = Modifier.fillMaxWidth(),
                        style = com.example.freshcook.presentation.ui.components.FreshCookButtonStyle.SECONDARY,
                    )
                }
            }
        }
        if (!showAll && attention.isNotEmpty()) {
            item(key = "attention") {
                val count = state.attentionProductCount
                FreshCookInfoBanner(
                    title = attentionTitle(count),
                    description = "Проверь сроки годности, чтобы использовать продукты вовремя",
                )
            }
        }
        if (!showAll && attention.isNotEmpty()) {
            item(key = "expiring-heading") { SectionTitle("Требуют внимания") }
            items(attention.take(3), key = { "attention-${it.batchId}" }) { product ->
                StockProductRow(product, onProductClick)
            }
        }
        if (showAll) {
            item(key = "all-heading") { SectionTitle("Найдено партий: ${visible.size}") }
            if (visible.isEmpty()) {
                item(key = "filtered-empty") {
                    Text("По выбранным фильтрам продуктов нет", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            visible.groupBy { BuiltInProductCategories.nameOf(it.categoryId) }.forEach { (name, products) ->
                item(key = "category-$name") {
                    androidx.compose.material3.TextButton(onClick = {
                        BuiltInProductCategories.entries
                            .firstOrNull { it.name == name }
                            ?.id
                            ?.let(onCategoryClick)
                    }) { SectionTitle(name) }
                }
                items(products, key = { "product-${it.batchId}" }) { product ->
                    StockProductRow(product, onProductClick)
                }
            }
        } else {
            if (visible.isNotEmpty()) item(key = "all-heading") { SectionTitle("Остальные продукты") }
            items(visible, key = { "product-${it.batchId}" }) { product ->
                StockProductRow(product, onProductClick)
            }
        }
        item(key = "add-product") {
            FreshCookButton(text = "Добавить продукт", onClick = onAddProduct, modifier = Modifier.fillMaxWidth())
        }
        if (!showAll) {
            item(key = "all-button") {
                FreshCookButton(
                    text = "Все продукты",
                    onClick = onShowAll,
                    modifier = Modifier.fillMaxWidth(),
                    style = com.example.freshcook.presentation.ui.components.FreshCookButtonStyle.SECONDARY,
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(vertical = 6.dp),
    )
}

@Composable
private fun StockProductRow(
    product: StockProductUi,
    onProductClick: (String) -> Unit,
) {
    FreshCookProductCard(
        name = product.name,
        quantityText = product.quantityText,
        storagePlace = "",
        expiryText = product.expiryText,
        status = product.status,
        imageUrl = product.imageUrl,
        showStatusBadge = true,
        onClick = { onProductClick(product.batchId) },
    )
}

private fun attentionTitle(count: Int): String =
    when {
        count % 10 == 1 && count % 100 != 11 -> "$count продукт требует внимания"
        count % 10 in 2..4 && count % 100 !in 12..14 -> "$count продукта требуют внимания"
        else -> "$count продуктов требуют внимания"
    }
