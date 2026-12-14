package com.example.freshcook.presentation.common

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FreshCookWindowLayoutTest {
    @Test
    fun portraitUsesAvailableWidth() {
        val layout = freshCookWindowLayout(390.dp, 844.dp)
        assertEquals(390.dp, layout.contentWidth)
        assertTrue(layout.compactWidth)
        assertFalse(layout.compactHeight)
    }

    @Test
    fun landscapeUsesAvailableWidthAndCompactHeight() {
        val layout = freshCookWindowLayout(844.dp, 390.dp)
        assertEquals(844.dp, layout.contentWidth)
        assertFalse(layout.compactWidth)
        assertTrue(layout.compactHeight)
    }

    @Test
    fun portraitTabletUsesAvailableWidth() {
        val layout = freshCookWindowLayout(800.dp, 1280.dp)
        assertEquals(800.dp, layout.contentWidth)
        assertFalse(layout.compactHeight)
    }

    @Test
    fun landscapeTabletLimitsContentWidth() {
        val layout = freshCookWindowLayout(1280.dp, 800.dp)
        assertEquals(960.dp, layout.contentWidth)
        assertFalse(layout.compactHeight)
    }

    @Test
    fun mediumWindowUsesAvailableWidth() {
        val layout = freshCookWindowLayout(768.dp, 900.dp)
        assertEquals(768.dp, layout.contentWidth)
        assertFalse(layout.compactWidth)
    }

    @Test
    fun mediumWindowDoesNotExceedAvailableWidth() {
        val layout = freshCookWindowLayout(600.dp, 800.dp)
        assertEquals(600.dp, layout.contentWidth)
        assertFalse(layout.compactWidth)
    }

    @Test
    fun compactHeightBoundary() {
        assertTrue(freshCookWindowLayout(390.dp, 479.dp).compactHeight)
        assertFalse(freshCookWindowLayout(390.dp, 480.dp).compactHeight)
    }
}
