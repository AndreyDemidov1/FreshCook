package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
private fun CategoryCardSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FreshCookCategoryCard("Молочные", 6, R.drawable.ic_milk, onClick = {}, modifier = Modifier.weight(1f))
                FreshCookCategoryCard("Овощи", 4, R.drawable.ic_carrot, onClick = {}, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FreshCookCategoryCard("Крупы", 8, R.drawable.ic_wheat, onClick = {}, modifier = Modifier.weight(1f))
                FreshCookCategoryCard("Мясо", 2, R.drawable.ic_meat, onClick = {}, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Preview(name = "Category cards – Light", widthDp = 390, showBackground = true)
@Composable
private fun CategoryCardsLightPreview() {
    FreshCookTheme(darkTheme = false) { CategoryCardSamples() }
}

@Preview(name = "Category cards – Dark", widthDp = 390, showBackground = true)
@Composable
private fun CategoryCardsDarkPreview() {
    FreshCookTheme(darkTheme = true) { CategoryCardSamples() }
}
