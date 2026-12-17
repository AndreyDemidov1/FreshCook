package com.example.freshcook.presentation.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.freshcook.R
import com.example.freshcook.presentation.common.LocalCompactHeight
import com.example.freshcook.presentation.common.LocalCompactWidth

/** Destinations displayed in the main bottom navigation bar. */
enum class FreshCookTab(
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int,
    @param:DrawableRes val selectedIconRes: Int,
    @param:DrawableRes val darkSelectedIconRes: Int,
) {
    PRODUCTS(R.string.products, R.drawable.ic_fridge, R.drawable.ic_fridge_selected, R.drawable.ic_fridge_selected_dark),
    RECIPES(R.string.recipes, R.drawable.ic_recipe, R.drawable.ic_recipe_selected, R.drawable.ic_recipe_selected_dark),
    SHOPPING(R.string.shopping, R.drawable.ic_bag, R.drawable.ic_bag_selected, R.drawable.ic_bag_selected_dark),
    CALENDAR(R.string.calendar, R.drawable.ic_calendar, R.drawable.ic_calendar_selected, R.drawable.ic_calendar_selected_dark),
}

/** Renders the bottom navigation component using the supplied values and callbacks. */
@Composable
fun FreshCookBottomNavigation(
    selectedTab: FreshCookTab,
    onTabSelected: (FreshCookTab) -> Unit,
    modifier: Modifier = Modifier,
    enabledTabs: Set<FreshCookTab> = FreshCookTab.entries.toSet(),
) {
    // Учитываем тему MaterialTheme, а не только системную тему:
    // Переключатель темы в галерее тоже меняет обводку выбранной иконки.
    val compactHeight = LocalCompactHeight.current
    val horizontalTabs = compactHeight && !LocalCompactWidth.current
    val showLabels = !compactHeight || horizontalTabs
    val isDarkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                    .padding(vertical = if (compactHeight) 2.dp else 7.dp)
                    .selectableGroup(),
        ) {
            FreshCookTab.entries.forEach { tab ->
                val tabLabel = stringResource(tab.labelRes)
                val selected = selectedTab == tab
                val enabled = tab in enabledTabs
                val interactionSource = remember(tab) { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val labelColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(durationMillis = 200),
                    label = "tab-color-${tab.name}",
                )
                val pressScale by animateFloatAsState(
                    targetValue = if (isPressed && enabled) 0.94f else 1f,
                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                    label = "tab-press-${tab.name}",
                )
                Column(
                    modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = if (compactHeight) 48.dp else 60.dp)
                            .alpha(if (enabled) 1f else 0.45f)
                            .scale(pressScale)
                            .semantics {
                                if (!showLabels) contentDescription = tabLabel
                                if (!enabled) disabled()
                            }.selectable(
                                selected = selected,
                                role = Role.Tab,
                                interactionSource = interactionSource,
                                indication = LocalIndication.current,
                                enabled = enabled,
                                onClick = { onTabSelected(tab) },
                            ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                ) {
                    val tabIcon: @Composable () -> Unit = {
                        Crossfade(
                            targetState = selected,
                            animationSpec = tween(durationMillis = 190),
                            label = "tab-icon-${tab.name}",
                        ) { active ->
                            Icon(
                                painter =
                                    painterResource(
                                        when {
                                            !active -> tab.iconRes
                                            isDarkTheme -> tab.darkSelectedIconRes
                                            else -> tab.selectedIconRes
                                        },
                                    ),
                                contentDescription = null,
                                modifier = Modifier.size(29.dp),
                                tint = if (!active && isDarkTheme) MaterialTheme.colorScheme.primary else Color.Unspecified,
                            )
                        }
                    }
                    val tabText: @Composable () -> Unit = {
                        Text(
                            text = tabLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = labelColor,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                        )
                    }
                    if (horizontalTabs) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        ) {
                            tabIcon()
                            tabText()
                        }
                    } else {
                        tabIcon()
                        if (showLabels) tabText()
                    }
                }
            }
        }
    }
}
