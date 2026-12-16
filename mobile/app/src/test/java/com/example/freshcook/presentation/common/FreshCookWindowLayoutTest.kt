package com.example.freshcook.presentation.common

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression tests for fresh cook window layout. */
class FreshCookWindowLayoutTest {
    /** Test case: portrait uses available width. */
    @Test
    fun portraitUsesAvailableWidth() {
        val layout = freshCookWindowLayout(390.dp, 844.dp)
        assertEquals(390.dp, layout.contentWidth)
        assertTrue(layout.compactWidth)
        assertFalse(layout.compactHeight)
    }

    /** Test case: landscape uses available width and compact height. */
    @Test
    fun landscapeUsesAvailableWidthAndCompactHeight() {
        val layout = freshCookWindowLayout(844.dp, 390.dp)
        assertEquals(844.dp, layout.contentWidth)
        assertFalse(layout.compactWidth)
        assertTrue(layout.compactHeight)
    }

    /** Test case: portrait tablet uses available width. */
    @Test
    fun portraitTabletUsesAvailableWidth() {
        val layout = freshCookWindowLayout(800.dp, 1280.dp)
        assertEquals(800.dp, layout.contentWidth)
        assertFalse(layout.compactHeight)
    }

    /** Test case: landscape tablet limits content width. */
    @Test
    fun landscapeTabletLimitsContentWidth() {
        val layout = freshCookWindowLayout(1280.dp, 800.dp)
        assertEquals(960.dp, layout.contentWidth)
        assertFalse(layout.compactHeight)
    }

    /** Test case: medium window uses available width. */
    @Test
    fun mediumWindowUsesAvailableWidth() {
        val layout = freshCookWindowLayout(768.dp, 900.dp)
        assertEquals(768.dp, layout.contentWidth)
        assertFalse(layout.compactWidth)
    }

    /** Test case: medium window does not exceed available width. */
    @Test
    fun mediumWindowDoesNotExceedAvailableWidth() {
        val layout = freshCookWindowLayout(600.dp, 800.dp)
        assertEquals(600.dp, layout.contentWidth)
        assertFalse(layout.compactWidth)
    }

    /** Test case: compact height boundary. */
    @Test
    fun compactHeightBoundary() {
        assertTrue(freshCookWindowLayout(390.dp, 479.dp).compactHeight)
        assertFalse(freshCookWindowLayout(390.dp, 480.dp).compactHeight)
    }
}
