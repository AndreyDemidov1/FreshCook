package com.example.freshcook.presentation.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.presentation.common.russianPlural

/** Renders the recipe card component using the supplied values and callbacks. */
@Composable
fun FreshCookRecipeCard(
    name: String,
    cookingMinutes: Int,
    servings: Int,
    availableIngredients: Int,
    totalIngredients: Int,
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
    @DrawableRes placeholderRes: Int = R.drawable.ic_image_placeholder,
    @DrawableRes imageRes: Int? = null,
    isLoading: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val texts = LocalResources.current
    val available = availableIngredients.coerceAtLeast(0)
    val details =
        when {
            isLoading -> {
                texts.getString(R.string.podbiraem_retsept)
            }

            cookingMinutes <= 0 && totalIngredients > 0 -> {
                texts.getString(R.string.ports_2, servings, totalIngredients) +
                    russianPlural(
                        totalIngredients,
                        texts.getString(R.string.ingredient_one),
                        texts.getString(R.string.ingredient_few),
                        texts.getString(R.string.ingredient_many),
                    )
            }

            cookingMinutes <= 0 -> {
                texts.getString(R.string.retsept_iz_kataloga)
            }

            totalIngredients > 0 && available >= totalIngredients -> {
                texts.getString(R.string.min_vsyo_est, cookingMinutes)
            }

            totalIngredients > 0 -> {
                texts.getString(R.string.min_iz_ingredientov, cookingMinutes, available, totalIngredients)
            }

            else -> {
                texts.getString(R.string.min_ports, cookingMinutes, servings)
            }
        }
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(19.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 2.dp,
                    )
                } else {
                    FreshCookCatalogImage(
                        imageUrl = imageUrl,
                        imageRes = imageRes,
                        placeholderRes = placeholderRes,
                        placeholderTint =
                            if (placeholderRes == R.drawable.ic_image_placeholder) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                null
                            },
                        contentDescription = name,
                        modifier = Modifier.size(56.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    if (onClick != null && !isLoading) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(15.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) { content() }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(15.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) { content() }
    }
}
