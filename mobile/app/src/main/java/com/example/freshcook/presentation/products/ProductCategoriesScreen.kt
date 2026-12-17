package com.example.freshcook.presentation.products

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import com.example.freshcook.R
import com.example.freshcook.domain.model.BuiltInProductCategories
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.ui.components.FreshCookCategoryCard
import com.example.freshcook.presentation.ui.components.FreshCookScreenState
import com.example.freshcook.presentation.ui.components.FreshCookStatePanel
import com.example.freshcook.presentation.ui.components.FreshCookTab

/** Renders the product categories screen from the supplied state and event callbacks. */
@Composable
fun ProductCategoriesScreen(
    state: ProductsUiState,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onCategoryClick: (String) -> Unit,
    snackbarHost: @Composable () -> Unit,
) {
    val texts = LocalResources.current
    FreshCookScreenFrame(
        texts.getString(R.string.kategorii),
        texts.getString(R.string.tvoi_zapasy_po_kategoriyam),
        darkTheme,
        onThemeChange,
        onBack,
        selectedTab = FreshCookTab.PRODUCTS,
        snackbarHost = snackbarHost,
        content = {
            when (state) {
                ProductsUiState.Loading -> {
                    item { FreshCookStatePanel(FreshCookScreenState.LOADING) }
                }

                is ProductsUiState.Error -> {
                    item {
                        FreshCookStatePanel(FreshCookScreenState.ERROR, description = state.message)
                    }
                }

                ProductsUiState.Empty -> {
                    item { FreshCookStatePanel(FreshCookScreenState.EMPTY) }
                }

                is ProductsUiState.Content -> {
                    items(BuiltInProductCategories.entries.size) { index ->
                        val category = BuiltInProductCategories.entries[index]
                        val count =
                            state.products
                                .filter { it.categoryId == category.id }
                                .map { it.productId }
                                .distinct()
                                .size
                        FreshCookCategoryCard(
                            name = category.name,
                            itemCount = count,
                            iconRes = categoryIcon(category.id),
                            onClick = { onCategoryClick(category.id) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
    )
}

private fun categoryIcon(id: String): Int =
    when (id) {
        "local:dairy" -> R.drawable.ic_milk
        "local:vegetables" -> R.drawable.ic_carrot
        "local:meat", "local:fish" -> R.drawable.ic_meat
        "local:grains", "local:bakery" -> R.drawable.ic_wheat
        "local:drinks" -> R.drawable.ic_bottle_of_milk
        else -> R.drawable.ic_fridge
    }
