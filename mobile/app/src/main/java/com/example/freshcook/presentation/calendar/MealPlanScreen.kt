package com.example.freshcook.presentation.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookDialog
import com.example.freshcook.presentation.ui.components.FreshCookTab

/** Renders the meal plan screen from the supplied state and event callbacks. */
@Composable
fun MealPlanScreen(
    items: List<PlannedRecipe>,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onProfileClick: () -> Unit,
    onTabSelected: (FreshCookTab) -> Unit,
    onOpenRecipe: (String) -> Unit,
    onRemove: (String) -> Unit,
    onShopping: () -> Unit,
    snackbarHost: @Composable () -> Unit,
) {
    val texts = LocalResources.current
    var pendingRemove by remember { mutableStateOf<String?>(null) }
    val totalPortions = items.sumOf { it.selection.portions }
    FreshCookScreenFrame(
        texts.getString(R.string.meal_plan),
        texts.getString(R.string.blyud_portsiy, items.size, totalPortions),
        darkTheme,
        onThemeChange,
        onBack,
        selectedTab = FreshCookTab.CALENDAR,
        onTabSelected = onTabSelected,
        onProfileClick = onProfileClick,
        snackbarHost = snackbarHost,
        content = {
            if (items.isEmpty()) {
                item {
                    Text(
                        texts.getString(R.string.v_plane_poka_net),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items.forEach { item ->
                item(key = item.selection.recipeId) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(
                                item.recipe?.title ?: texts.getString(R.string.retsept_nedostupen_oflayn),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                texts.getString(R.string.portsiy, item.selection.portions),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                FreshCookButton(
                                    text = texts.getString(R.string.podrobnee),
                                    onClick = { onOpenRecipe(item.selection.recipeId) },
                                    modifier = Modifier.weight(1f),
                                    style = FreshCookButtonStyle.SECONDARY,
                                )
                                OutlinedButton(
                                    onClick = { pendingRemove = item.selection.recipeId },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    colors =
                                        ButtonDefaults.outlinedButtonColors(
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                        ),
                                ) {
                                    Text(texts.getString(R.string.ubrat))
                                }
                            }
                        }
                    }
                }
            }
            item { FreshCookButton(texts.getString(R.string.otkryt_spisok_pokupok), onShopping, Modifier.fillMaxWidth()) }
        },
    )
    pendingRemove?.let { id ->
        FreshCookDialog(
            texts.getString(R.string.udalit_retsept_iz_plana),
            texts.getString(R.string.delete),
            onDismiss = { pendingRemove = null },
            onConfirm = {
                pendingRemove = null
                onRemove(id)
            },
        ) {
            Text(texts.getString(R.string.plan_i_rasschitannye_pokupki))
        }
    }
}
