package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Composable
private fun ProductCardSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FreshCookProductCard(
                name = "Молоко",
                quantityText = "1 л",
                storagePlace = "Холодильник",
                expiryText = "до 02.11",
                status = FreshnessStatus.EXPIRING,
                placeholderRes = R.drawable.ic_bottle_of_milk,
            )
            FreshCookProductCard(
                name = "Йогурт",
                quantityText = "2 шт.",
                storagePlace = "Холодильник",
                expiryText = "до 03.11",
                status = FreshnessStatus.FRESH,
                placeholderRes = R.drawable.ic_yogurt,
            )
            FreshCookProductCard(
                name = "Твёрдый сыр",
                quantityText = "200 г",
                storagePlace = "Холодильник",
                expiryText = "до 09.11",
                status = FreshnessStatus.FRESH,
                placeholderRes = R.drawable.ic_cheese,
            )
        }
    }
}

@Preview(name = "Product cards – Light", widthDp = 390, showBackground = true)
@Composable
private fun ProductCardsLightPreview() {
    FreshCookTheme(darkTheme = false) { ProductCardSamples() }
}

@Preview(name = "Product cards – Dark", widthDp = 390, showBackground = true)
@Composable
private fun ProductCardsDarkPreview() {
    FreshCookTheme(darkTheme = true) { ProductCardSamples() }
}
