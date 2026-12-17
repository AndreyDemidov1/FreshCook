package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Composable
private fun CatalogImageSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FreshCookCatalogImage(
                    imageUrl = null,
                    imageRes = R.drawable.img_pasta_mushrooms,
                    contentDescription = "Паста, всё изображение",
                    modifier = Modifier.size(72.dp),
                    contentScale = ContentScale.Fit,
                )
                FreshCookCatalogImage(
                    imageUrl = null,
                    placeholderRes = R.drawable.ic_image_placeholder,
                    contentDescription = "Нет изображения",
                    modifier = Modifier.size(72.dp),
                )
                FreshCookCatalogImage(
                    imageUrl = null,
                    placeholderRes = R.drawable.ic_milk,
                    contentDescription = "Значок категории",
                    modifier = Modifier.size(72.dp),
                )
            }
        }
    }
}

@Preview(name = "Catalog images – Light", widthDp = 390, showBackground = true)
@Composable
private fun CatalogImagesLightPreview() {
    FreshCookTheme(darkTheme = false) { CatalogImageSamples() }
}

@Preview(name = "Catalog images – Dark", widthDp = 390, showBackground = true)
@Composable
private fun CatalogImagesDarkPreview() {
    FreshCookTheme(darkTheme = true) { CatalogImageSamples() }
}
