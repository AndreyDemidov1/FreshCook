package com.example.freshcook.presentation.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.ScaleFactor
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.example.freshcook.R

/** Показывает всё фото, ограничивая увеличение маленьких оригиналов. */
object FreshCookDetailImageScale : ContentScale {
    /** Computes the image scaling factor for the supplied source and destination sizes. */
    override fun computeScaleFactor(
        srcSize: Size,
        dstSize: Size,
    ): ScaleFactor {
        val fit = ContentScale.Fit.computeScaleFactor(srcSize, dstSize)
        return ScaleFactor(fit.scaleX.coerceAtMost(1.5f), fit.scaleY.coerceAtMost(1.5f))
    }
}

/** Renders the catalog image component using the supplied values and callbacks. */
@Composable
fun FreshCookCatalogImage(
    imageUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    @DrawableRes placeholderRes: Int = R.drawable.ic_image_placeholder,
    @DrawableRes imageRes: Int? = null,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderTint: Color? = null,
    imagePadding: Dp = 0.dp,
    allowFullscreen: Boolean = false,
) {
    val texts = LocalResources.current
    var showFullscreen by rememberSaveable(imageUrl) { mutableStateOf(false) }
    val imageModifier = modifier.clip(RoundedCornerShape(12.dp))
    when {
        !imageUrl.isNullOrBlank() -> {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                modifier = imageModifier.background(MaterialTheme.colorScheme.surface),
                contentScale = contentScale,
                success = {
                    SubcomposeAsyncImageContent(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .then(
                                    if (allowFullscreen) {
                                        Modifier.clickable(onClickLabel = texts.getString(R.string.open_photo)) { showFullscreen = true }
                                    } else {
                                        Modifier
                                    },
                                ).padding(imagePadding),
                    )
                },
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
                    modifier = Modifier.fillMaxSize().padding(imagePadding),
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
    if (showFullscreen && allowFullscreen && !imageUrl.isNullOrBlank()) {
        FreshCookPhotoViewer(imageUrl, contentDescription, onDismiss = { showFullscreen = false })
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
