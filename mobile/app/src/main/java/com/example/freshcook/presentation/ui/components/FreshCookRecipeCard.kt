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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.presentation.common.russianPlural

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
    val available = availableIngredients.coerceAtLeast(0)
    val details =
        when {
            isLoading -> {
                "Подбираем рецепт"
            }

            cookingMinutes <= 0 && totalIngredients > 0 -> {
                "$servings порц. · $totalIngredients " +
                    russianPlural(totalIngredients, "ингредиент", "ингредиента", "ингредиентов")
            }

            cookingMinutes <= 0 -> {
                "Рецепт из каталога"
            }

            totalIngredients > 0 && available >= totalIngredients -> {
                "$cookingMinutes мин · всё есть"
            }

            totalIngredients > 0 -> {
                "$cookingMinutes мин · $available из $totalIngredients ингредиентов"
            }

            else -> {
                "$cookingMinutes мин · $servings порц."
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
