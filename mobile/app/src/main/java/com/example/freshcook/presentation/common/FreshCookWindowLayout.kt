package com.example.freshcook.presentation.common

import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

/** Resolved content width and compact-dimension flags for a Compose window. */
internal data class FreshCookWindowLayout(
    val contentWidth: Dp,
    val compactHeight: Boolean,
    val compactWidth: Boolean,
)

/** Calculates the content width and compact-height or compact-width flags from the window size. */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
internal fun freshCookWindowLayout(
    width: Dp,
    height: Dp,
): FreshCookWindowLayout {
    val windowSize = WindowSizeClass.calculateFromSize(DpSize(width, height))
    val compactHeight = windowSize.heightSizeClass == WindowHeightSizeClass.Compact
    val compactWidth = windowSize.widthSizeClass == WindowWidthSizeClass.Compact
    val maxContentWidth = if (compactHeight || compactWidth) width else 960.dp
    return FreshCookWindowLayout(
        contentWidth = minOf(width, maxContentWidth),
        compactHeight = compactHeight,
        compactWidth = compactWidth,
    )
}
