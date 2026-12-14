package com.example.freshcook.presentation.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp

internal val LocalCompactHeight = staticCompositionLocalOf { false }
internal val LocalCompactWidth = staticCompositionLocalOf { true }

/** Keeps the existing single-column layout readable in a resizable window. */
@Composable
fun FreshCookAdaptiveScaffold(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.background,
    snackbarHost: @Composable () -> Unit = {},
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    hasBottomNavigation: Boolean = true,
    content: @Composable (PaddingValues) -> Unit,
) {
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val horizontalInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
    val horizontalPadding = horizontalInsets.asPaddingValues()
    val direction = LocalLayoutDirection.current
    Surface(modifier = modifier.fillMaxSize(), color = containerColor) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val horizontalSpace = horizontalPadding.calculateLeftPadding(direction) + horizontalPadding.calculateRightPadding(direction)
            val safeWidth = (maxWidth - horizontalSpace).coerceAtLeast(0.dp)
            val layout = freshCookWindowLayout(safeWidth, maxHeight)
            val reserveSnackbarSpace = layout.compactHeight && !keyboardVisible
            CompositionLocalProvider(
                LocalCompactHeight provides layout.compactHeight,
                LocalCompactWidth provides layout.compactWidth,
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = containerColor,
                    contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical),
                    snackbarHost = {
                        if (!reserveSnackbarSpace) {
                            Box(Modifier.windowInsetsPadding(horizontalInsets).widthIn(max = layout.contentWidth)) {
                                snackbarHost()
                            }
                        }
                    },
                    topBar = {
                        Box(
                            Modifier.fillMaxWidth().windowInsetsPadding(horizontalInsets),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Box(Modifier.widthIn(max = layout.contentWidth).fillMaxWidth()) { topBar() }
                        }
                    },
                    bottomBar = {
                        if (!keyboardVisible) {
                            Column(Modifier.fillMaxWidth()) {
                                if (reserveSnackbarSpace) {
                                    Box(
                                        Modifier.fillMaxWidth().windowInsetsPadding(horizontalInsets),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(Modifier.widthIn(max = 480.dp).fillMaxWidth()) { snackbarHost() }
                                    }
                                }
                                bottomBar()
                                if (!hasBottomNavigation) {
                                    Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.safeDrawing))
                                }
                            }
                        }
                    },
                    content = { padding ->
                        Box(
                            Modifier.fillMaxSize().windowInsetsPadding(horizontalInsets),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Box(Modifier.widthIn(max = layout.contentWidth).fillMaxSize()) {
                                content(padding)
                            }
                        }
                    },
                )
            }
        }
    }
}
