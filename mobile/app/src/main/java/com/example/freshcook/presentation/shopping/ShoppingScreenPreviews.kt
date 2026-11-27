package com.example.freshcook.presentation.shopping

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.ShoppingItem
import com.example.freshcook.domain.model.ShoppingSource
import com.example.freshcook.presentation.ui.theme.FreshCookTheme
import java.math.BigDecimal

@Preview(name = "Покупки – светлая", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun ShoppingLightPreview() {
    FreshCookTheme(darkTheme = false) {
        ShoppingScreen(
            state =
                ShoppingUiState(
                    loading = false,
                    items =
                        listOf(
                            ShoppingItem("g1", "Молоко", BigDecimal.ONE, MeasurementUnit.LITER, ShoppingSource.GENERATED),
                            ShoppingItem("m1", "Хлеб", BigDecimal.ONE, MeasurementUnit.PIECE, ShoppingSource.MANUAL, true),
                        ),
                ),
            darkTheme = false,
            onThemeChange = {},
            onProfileClick = {},
            onTabSelected = {},
            onAddManual = { _, _, _ -> },
            onCheckedChange = { _, _ -> },
            onDelete = {},
            onRefreshGenerated = {},
        )
    }
}
