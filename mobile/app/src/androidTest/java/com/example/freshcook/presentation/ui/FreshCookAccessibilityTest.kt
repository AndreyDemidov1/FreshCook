package com.example.freshcook.presentation.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.freshcook.presentation.common.LocalCompactHeight
import com.example.freshcook.presentation.common.LocalCompactWidth
import com.example.freshcook.presentation.ui.components.FreshCookBottomNavigation
import com.example.freshcook.presentation.ui.components.FreshCookPasswordField
import com.example.freshcook.presentation.ui.components.FreshCookTab
import com.example.freshcook.presentation.ui.components.FreshCookTopAppBar
import com.example.freshcook.presentation.ui.theme.FreshCookTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Regression tests for fresh cook accessibility. */
class FreshCookAccessibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    /** Test case: navigation exposes selected tab and accessible actions. */
    @Test
    fun navigationExposesSelectedTabAndAccessibleActions() {
        var clicked: FreshCookTab? = null
        composeRule.setContent {
            FreshCookTheme(darkTheme = false) {
                CompositionLocalProvider(LocalCompactHeight provides true, LocalCompactWidth provides true) {
                    FreshCookBottomNavigation(FreshCookTab.PRODUCTS, { clicked = it })
                }
            }
        }
        composeRule.onNodeWithContentDescription("Продукты").assertIsSelected()
        composeRule.onNodeWithContentDescription("Рецепты").performClick()
        composeRule.runOnIdle { assertEquals(FreshCookTab.RECIPES, clicked) }
    }

    /** Test case: password visibility action has accessible label. */
    @Test
    fun passwordVisibilityActionHasAccessibleLabel() {
        composeRule.setContent {
            FreshCookTheme(darkTheme = false) {
                FreshCookPasswordField("password123", {}, "Пароль")
            }
        }
        composeRule.onNodeWithText("Пароль").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Показать пароль").performClick()
        composeRule.onNodeWithContentDescription("Скрыть пароль").assertIsDisplayed()
    }

    /** Test case: compact header preserves visual sizes and accessible actions. */
    @Test
    fun compactHeaderPreservesVisualSizesAndAccessibleActions() {
        var backClicked = false
        var profileClicked = false
        var darkThemeRequested = false
        composeRule.setContent {
            FreshCookTheme(darkTheme = false) {
                CompositionLocalProvider(LocalCompactHeight provides true) {
                    FreshCookTopAppBar(
                        title = "Мои продукты",
                        subtitle = "Все запасы под рукой",
                        darkTheme = false,
                        onThemeChange = { darkThemeRequested = it },
                        onBackClick = { backClicked = true },
                        onProfileClick = { profileClicked = true },
                    )
                }
            }
        }
        composeRule.onNodeWithContentDescription("Назад").assertWidthIsEqualTo(32.dp).performClick()
        composeRule.onNodeWithContentDescription("Включить тёмную тему").assertWidthIsEqualTo(36.dp).performClick()
        composeRule.onNodeWithContentDescription("Мой аккаунт").assertWidthIsEqualTo(36.dp).performClick()
        composeRule.runOnIdle {
            assertTrue(backClicked)
            assertTrue(darkThemeRequested)
            assertTrue(profileClicked)
        }
    }
}
