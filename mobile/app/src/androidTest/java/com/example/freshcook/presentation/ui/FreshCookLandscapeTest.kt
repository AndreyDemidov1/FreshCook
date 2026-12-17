package com.example.freshcook.presentation.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import com.example.freshcook.presentation.common.LocalCompactHeight
import com.example.freshcook.presentation.products.ProductsScreen
import com.example.freshcook.presentation.products.ProductsUiState
import com.example.freshcook.presentation.ui.components.FreshCookDialog
import com.example.freshcook.presentation.ui.components.FreshCookUnitSelector
import com.example.freshcook.presentation.ui.theme.FreshCookTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Regression tests for fresh cook landscape. */
class FreshCookLandscapeTest {
    @get:Rule
    val composeRule = createComposeRule()

    /** Test case: empty products allows adding even in short window. */
    @Test
    fun emptyProductsAllowsAddingEvenInShortWindow() {
        var clicked = false
        composeRule.setContent {
            FreshCookTheme(darkTheme = false) {
                ProductsScreen(
                    uiState = ProductsUiState.Empty,
                    darkTheme = false,
                    showAll = false,
                    onThemeChange = {},
                    onShowAll = {},
                    onBack = {},
                    onRetry = {},
                    onAddProduct = { clicked = true },
                    onProductClick = {},
                    onProfileClick = {},
                    modifier = Modifier.size(width = 390.dp, height = 220.dp),
                )
            }
        }
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Добавить продукт"))
        composeRule.onNodeWithText("Добавить продукт").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertTrue(clicked) }
    }

    /** Test case: long dialog allows scrolling to confirm. */
    @Test
    fun longDialogAllowsScrollingToConfirm() {
        var clicked = false
        composeRule.setContent {
            FreshCookTheme(darkTheme = false) {
                FreshCookDialog("Проверка", "Подтвердить", {}, { clicked = true }) {
                    Spacer(Modifier.height(1000.dp))
                }
            }
        }
        composeRule
            .onNodeWithText("Подтвердить")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.runOnIdle { assertTrue(clicked) }
    }

    /** Test case: compact menu allows selecting last option. */
    @Test
    fun compactMenuAllowsSelectingLastOption() {
        composeRule.setContent {
            FreshCookTheme(darkTheme = false) {
                CompositionLocalProvider(LocalCompactHeight provides true) {
                    var selection by remember { mutableStateOf("Вариант 1") }
                    FreshCookUnitSelector(
                        unit = selection,
                        onUnitChange = { selection = it },
                        modifier = Modifier.width(350.dp),
                        units = (1..10).map { "Вариант $it" },
                        label = "Категория",
                    )
                }
            }
        }
        composeRule.onNodeWithContentDescription("Категория: Вариант 1").performClick()
        composeRule
            .onNodeWithText("Вариант 10")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.onNodeWithContentDescription("Категория: Вариант 10").assertIsDisplayed()
    }
}
