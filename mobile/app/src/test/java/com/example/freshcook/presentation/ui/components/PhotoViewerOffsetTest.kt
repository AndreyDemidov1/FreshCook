package com.example.freshcook.presentation.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoViewerOffsetTest {
    @Test
    fun fittedImageCannotBePannedAway() {
        assertEquals(Offset.Zero, clampPhotoOffset(Offset(100f, -100f), 1f, IntSize(400, 800), IntSize(100, 400)))
    }

    @Test
    fun zoomedPortraitCanMoveOnlyWithinImageBounds() {
        assertEquals(
            Offset(0f, -400f),
            clampPhotoOffset(Offset(500f, -1000f), 2f, IntSize(400, 800), IntSize(100, 400)),
        )
    }

    @Test
    fun zoomedPortraitCannotMoveHorizontallyInEitherDirection() {
        assertEquals(
            Offset(0f, 400f),
            clampPhotoOffset(Offset(-500f, 1000f), 2f, IntSize(400, 800), IntSize(100, 400)),
        )
    }

    @Test
    fun zoomedLandscapeCannotMoveVertically() {
        assertEquals(
            Offset(-200f, 0f),
            clampPhotoOffset(Offset(-500f, -1000f), 2f, IntSize(400, 800), IntSize(400, 100)),
        )
    }

    @Test
    fun missingImageSizeCannotBePanned() {
        assertEquals(Offset.Zero, clampPhotoOffset(Offset(100f, 100f), 3f, IntSize(400, 800), IntSize.Zero))
    }
}
