package com.example.freshcook.presentation.products

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.freshcook.presentation.ui.components.FreshnessStatus
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Preview(name = "Продукты — пусто", widthDp = 390, showBackground = true)
@Composable
private fun EmptyProductsPreview() {
    FreshCookTheme(darkTheme = false) {
        ExampleProductsScreen(ProductsUiState.Empty, darkTheme = false)
    }
}

@Preview(name = "Продукты — загрузка", widthDp = 390, showBackground = true)
@Composable
private fun LoadingProductsPreview() {
    FreshCookTheme(darkTheme = false) {
        ExampleProductsScreen(ProductsUiState.Loading, darkTheme = false)
    }
}

@Preview(name = "Продукты — ошибка", widthDp = 390, showBackground = true)
@Composable
private fun ErrorProductsPreview() {
    FreshCookTheme(darkTheme = false) {
        ExampleProductsScreen(ProductsUiState.Error("Не удалось прочитать локальные данные"), darkTheme = false)
    }
}

@Preview(name = "Телефон — портрет", widthDp = 390, heightDp = 844, showBackground = true)
@Preview(name = "Телефон — альбом", widthDp = 844, heightDp = 390, showBackground = true)
@Preview(name = "Планшет", widthDp = 800, heightDp = 1100, showBackground = true)
@Preview(name = "Телефон — крупный шрифт", widthDp = 390, heightDp = 844, fontScale = 2f, showBackground = true)
@Composable
private fun ProductsContentPreview() {
    FreshCookTheme(darkTheme = false) {
        ExampleProductsScreen(exampleState(), darkTheme = false)
    }
}

@Preview(name = "Продукты — тёмная тема", widthDp = 390, showBackground = true)
@Composable
private fun DarkProductsContentPreview() {
    FreshCookTheme(darkTheme = true) {
        ExampleProductsScreen(exampleState(), darkTheme = true)
    }
}

@Composable
private fun ExampleProductsScreen(
    state: ProductsUiState,
    darkTheme: Boolean,
) {
    ProductsScreen(
        uiState = state,
        darkTheme = darkTheme,
        showAll = false,
        onThemeChange = {},
        onShowAll = {},
        onBack = {},
        onRetry = {},
        onAddProduct = {},
        onProductClick = {},
        onProfileClick = {},
    )
}

/** Данные только для Compose Preview — в рабочем приложении они не используются. */
private fun exampleState(): ProductsUiState.Content =
    ProductsUiState.Content(
        products =
            listOf(
                StockProductUi("b1", "milk", "Молоко", "1 л", "до 25.11.2026", null, FreshnessStatus.EXPIRING),
                StockProductUi("b2", "rice", "Рис", "500 г", "до 04.03.2027", null, FreshnessStatus.FRESH),
            ),
        uniqueProductCount = 2,
        attentionProductCount = 1,
    )
