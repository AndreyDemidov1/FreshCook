package com.example.freshcook.presentation.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.freshcook.R

/** Renders the product card component using the supplied values and callbacks. */
@Composable
fun FreshCookProductCard(
    name: String,
    quantityText: String,
    storagePlace: String,
    expiryText: String,
    status: FreshnessStatus,
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
    @DrawableRes placeholderRes: Int = R.drawable.ic_image_placeholder,
    onClick: (() -> Unit)? = null,
    showStatusBadge: Boolean = false,
) {
    val subtitle =
        buildString {
            append(quantityText)
            if (expiryText.isNotBlank()) {
                append(" · ")
                append(expiryText)
            } else if (storagePlace.isNotBlank()) {
                append(" · ")
                append(storagePlace)
            }
        }
    val cardContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (imageUrl.isNullOrBlank() && placeholderRes != R.drawable.ic_image_placeholder) {
                FreshCookIconTile(iconRes = placeholderRes, size = 68.dp, iconSize = 40.dp)
            } else {
                FreshCookCatalogImage(
                    imageUrl = imageUrl,
                    contentDescription = name,
                    placeholderRes = placeholderRes,
                    modifier = Modifier.size(68.dp),
                    contentScale = ContentScale.Fit,
                    placeholderTint = MaterialTheme.colorScheme.primary,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (showStatusBadge) FreshCookStatusBadge(status)
            }
        }
    }
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(15.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) { cardContent() }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(15.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) { cardContent() }
    }
}
