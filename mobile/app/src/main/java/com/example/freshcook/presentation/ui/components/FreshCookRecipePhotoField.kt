package com.example.freshcook.presentation.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.freshcook.R

/** Поле обложки рецепта с подписью и действием выбора изображения. */
@Composable
fun FreshCookRecipePhotoField(
    caption: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
    @DrawableRes imageRes: Int? = null,
    enabled: Boolean = true,
) {
    val hasImage = !imageUrl.isNullOrBlank() || imageRes != null
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(17.dp))
                .clickable(enabled = enabled, onClick = onClick),
    ) {
        FreshCookCatalogImage(
            imageUrl = imageUrl,
            imageRes = imageRes,
            placeholderRes = R.drawable.ic_image_placeholder,
            contentDescription = caption,
            modifier = Modifier.matchParentSize(),
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (hasImage) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .then(
                        if (hasImage) {
                            Modifier.background(
                                color = Color.Black.copy(alpha = 0.58f),
                                shape = RoundedCornerShape(topEnd = 8.dp),
                            )
                        } else {
                            Modifier
                        },
                    ).padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}
