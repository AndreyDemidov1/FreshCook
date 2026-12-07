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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookDialog
import com.example.freshcook.presentation.ui.components.FreshCookTab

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
    var pendingRemove by remember { mutableStateOf<String?>(null) }
    val totalPortions = items.sumOf { it.selection.portions }
    FreshCookScreenFrame(
        "План приготовления",
        "Блюд: ${items.size} · Порций: $totalPortions",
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
                        "В плане пока нет рецептов. Выбери блюдо на экране «Рецепты».",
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
                                item.recipe?.title ?: "Рецепт недоступен офлайн",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text("Порций: ${item.selection.portions}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                FreshCookButton(
                                    text = "Подробнее",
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
                                    Text("Убрать")
                                }
                            }
                        }
                    }
                }
            }
            item { FreshCookButton("Открыть список покупок", onShopping, Modifier.fillMaxWidth()) }
        },
    )
    pendingRemove?.let { id ->
        FreshCookDialog(
            "Удалить рецепт из плана?",
            "Удалить",
            onDismiss = { pendingRemove = null },
            onConfirm = {
                pendingRemove = null
                onRemove(id)
            },
        ) {
            Text("План и рассчитанные покупки будут обновлены.")
        }
    }
}
