package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import coil3.request.ImageRequest
import com.example.freshcook.R

/** Полноэкранный просмотр с сохранением пропорций и ограниченным масштабом. */
@Composable
internal fun FreshCookPhotoViewer(
    imageUrl: String,
    contentDescription: String,
    onDismiss: () -> Unit,
) {
    val texts = LocalResources.current
    var scale by remember(imageUrl) { mutableFloatStateOf(1f) }
    var offset by remember(imageUrl) { mutableStateOf(Offset.Zero) }
    var viewport by remember { mutableStateOf(IntSize.Zero) }
    var imageSize by remember(imageUrl) { mutableStateOf(IntSize.Zero) }
    val transformState =
        rememberTransformableState { zoom, pan, _ ->
            val nextScale = (scale * zoom).coerceIn(1f, 5f)
            val nextOffset = offset * (nextScale / scale) + pan
            offset = clampPhotoOffset(nextOffset, nextScale, viewport, imageSize)
            scale = nextScale
        }
    val context = LocalContext.current
    // Request a larger decode for zoom without loading unbounded original bitmaps.
    val request =
        remember(context, imageUrl) {
            ImageRequest
                .Builder(context)
                .data(imageUrl)
                .size(2048, 2048)
                .build()
        }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black).safeDrawingPadding()) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .onSizeChanged {
                            viewport = it
                            offset = clampPhotoOffset(offset, scale, it, imageSize)
                        }.transformable(transformState),
                contentAlignment = Alignment.Center,
            ) {
                SubcomposeAsyncImage(
                    model = request,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    onSuccess = {
                        imageSize = IntSize(it.result.image.width, it.result.image.height)
                        offset = clampPhotoOffset(offset, scale, viewport, imageSize)
                    },
                    success = {
                        SubcomposeAsyncImageContent(
                            modifier =
                                Modifier.fillMaxSize().graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offset.x
                                    translationY = offset.y
                                },
                        )
                    },
                    loading = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    },
                    error = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(texts.getString(R.string.ne_udalos_otkryt_fotografiyu), color = Color.White)
                        }
                    },
                )
            }
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                Text(texts.getString(R.string.close), color = Color.White)
            }
        }
    }
}

/** Constrains the photo pan offset to the scaled image and viewport bounds. */
internal fun clampPhotoOffset(
    offset: Offset,
    scale: Float,
    viewport: IntSize,
    imageSize: IntSize,
): Offset {
    if (viewport.width <= 0 || viewport.height <= 0 || imageSize.width <= 0 || imageSize.height <= 0) return Offset.Zero
    if (scale <= 1f) return Offset.Zero
    val fit = minOf(viewport.width.toFloat() / imageSize.width, viewport.height.toFloat() / imageSize.height)
    val maxX = ((imageSize.width * fit * scale - viewport.width) / 2f).coerceAtLeast(0f)
    val maxY = ((imageSize.height * fit * scale - viewport.height) / 2f).coerceAtLeast(0f)
    return Offset(
        if (maxX == 0f) 0f else offset.x.coerceIn(-maxX, maxX),
        if (maxY == 0f) 0f else offset.y.coerceIn(-maxY, maxY),
    )
}
