package com.example.freshcook.presentation.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.domain.model.BuiltInProductCategories
import com.example.freshcook.presentation.common.FreshCookAdaptiveScaffold
import com.example.freshcook.presentation.common.LocalCompactHeight
import com.example.freshcook.presentation.common.dismissKeyboardOnTap
import com.example.freshcook.presentation.common.russianPlural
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
    modifier: Modifier = Modifier,
    onTabSelected: (FreshCookTab) -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    selectedCategoryId: String? = null,
    onShowCategories: () -> Unit = {},
    onCategoryClick: (String) -> Unit = {},
) {
    val texts = LocalResources.current
    var category by rememberSaveable(selectedCategoryId) { mutableStateOf(selectedCategoryId.orEmpty()) }
    FreshCookAdaptiveScaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = snackbarHost,
        topBar = {
            FreshCookTopAppBar(
                title =
                    if (showAll && category.isNotBlank()) {
                        BuiltInProductCategories.nameOf(category)
                    } else if (showAll) {
                        texts.getString(R.string.all_products)
                    } else {
                        texts.getString(R.string.my_products)
                    },
                subtitle =
                    when {
                        showAll -> texts.getString(R.string.produkty_sokhranyonnye_na_ustroystve)
                        uiState == ProductsUiState.Empty -> texts.getString(R.string.spisok_poka_pust)
                        else -> texts.getString(R.string.vse_zapasy_pod_rukoy)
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
                    title = texts.getString(R.string.zagruzhaem_produkty),
                    description = texts.getString(R.string.chitaem_sokhranyonnye_zapasy),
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
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 22.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    FreshCookStatePanel(
                        state = FreshCookScreenState.ERROR,
                        title = texts.getString(R.string.ne_udalos_prochitat_produkty),
                        description = uiState.message,
                    )
                    FreshCookButton(text = texts.getString(R.string.retry), onClick = onRetry, modifier = Modifier.fillMaxWidth())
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
    val texts = LocalResources.current
    val compactHeight = LocalCompactHeight.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding =
            PaddingValues(
                start = 22.dp,
                end = 22.dp,
                top = if (compactHeight) 8.dp else 40.dp,
                bottom = 16.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(if (compactHeight) 10.dp else 46.dp),
    ) {
        item(key = "empty-state") {
            FreshCookStatePanel(state = FreshCookScreenState.EMPTY)
        }
        item(key = "add-product") {
            FreshCookButton(
                text = texts.getString(R.string.add_product),
                onClick = onAddProduct,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun StateContent(
    state: FreshCookScreenState,
    title: String,
    description: String,
    padding: PaddingValues,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp),
    ) {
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
    val texts = LocalResources.current
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    val filterLabels =
        listOf(
            texts.getString(R.string.filter_all),
            texts.getString(R.string.filter_expiring),
            texts.getString(R.string.filter_expired),
        )
    val filteredProducts =
        if (showAll) {
            state.products.filter { product ->
                (category.isBlank() || product.categoryId == category) &&
                    product.name.contains(query.trim(), ignoreCase = true) &&
                    (
                        filter == 0 || (filter == 1 && product.status == FreshnessStatus.EXPIRING) ||
                            (filter == 2 && product.status == FreshnessStatus.EXPIRED)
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
                        placeholder = texts.getString(R.string.poisk_po_nazvaniyu_produkta),
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_search),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        items(filterLabels.size) { index ->
                            FreshCookCategoryChip(filterLabels[index], filter == index, { filter = index })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        item {
                            FreshCookCategoryChip(texts.getString(R.string.vse_kategorii), category.isEmpty(), { onCategoryChange("") })
                        }
                        items(BuiltInProductCategories.entries.size) { index ->
                            val item = BuiltInProductCategories.entries[index]
                            FreshCookCategoryChip(item.name, category == item.id, { onCategoryChange(item.id) })
                        }
                    }
                    FreshCookButton(
                        text = texts.getString(R.string.kategorii_produktov),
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
                    title =
                        russianPlural(
                            count,
                            texts.getString(R.string.attention_product_count_one, count),
                            texts.getString(R.string.attention_product_count_few, count),
                            texts.getString(R.string.attention_product_count_many, count),
                        ),
                    description = texts.getString(R.string.prover_sroki_godnosti_chtoby),
                )
            }
        }
        if (!showAll && attention.isNotEmpty()) {
            item(key = "expiring-heading") { SectionTitle(texts.getString(R.string.trebuyut_vnimaniya)) }
            items(attention.take(3), key = { "attention-${it.batchId}" }) { product ->
                StockProductRow(product, onProductClick)
            }
        }
        if (showAll) {
            item(key = "all-heading") { SectionTitle(texts.getString(R.string.naydeno_partiy, visible.size)) }
            if (visible.isEmpty()) {
                item(key = "filtered-empty") {
                    Text(texts.getString(R.string.po_vybrannym_filtram_produktov), color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            if (visible.isNotEmpty()) item(key = "all-heading") { SectionTitle(texts.getString(R.string.ostalnye_produkty)) }
            items(visible, key = { "product-${it.batchId}" }) { product ->
                StockProductRow(product, onProductClick)
            }
        }
        item(key = "add-product") {
            FreshCookButton(text = texts.getString(R.string.add_product), onClick = onAddProduct, modifier = Modifier.fillMaxWidth())
        }
        if (!showAll) {
            item(key = "all-button") {
                FreshCookButton(
                    text = texts.getString(R.string.all_products),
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
