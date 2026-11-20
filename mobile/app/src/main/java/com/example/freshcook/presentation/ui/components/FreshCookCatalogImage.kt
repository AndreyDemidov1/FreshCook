package com.example.freshcook.presentation.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.example.freshcook.R

@Composable
fun FreshCookCatalogImage(
    imageUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    @DrawableRes placeholderRes: Int = R.drawable.ic_image_placeholder,
    @DrawableRes imageRes: Int? = null,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderTint: Color? = null,
) {
    val imageModifier = modifier.clip(RoundedCornerShape(12.dp))
    when {
        !imageUrl.isNullOrBlank() -> {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                modifier = imageModifier,
                contentScale = contentScale,
                loading = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                error = {
                    CatalogImagePlaceholder(
                        iconRes = placeholderRes,
                        contentDescription = contentDescription,
                        modifier = Modifier.fillMaxSize(),
                        iconTint = placeholderTint,
                    )
                },
            )
        }

        imageRes != null -> {
            Surface(
                modifier = imageModifier,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = contentScale,
                )
            }
        }

        else -> {
            CatalogImagePlaceholder(
                iconRes = placeholderRes,
                contentDescription = contentDescription,
                modifier = imageModifier,
                iconTint = placeholderTint,
            )
        }
    }
}

@Composable
private fun CatalogImagePlaceholder(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    iconTint: Color? = null,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                modifier = Modifier.size(34.dp),
                tint = iconTint ?: freshCookIconTintForTheme(iconRes),
            )
        }
    }
}
