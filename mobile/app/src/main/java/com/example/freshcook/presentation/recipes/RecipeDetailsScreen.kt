package com.example.freshcook.presentation.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.freshcook.domain.model.RecipeIngredient
import com.example.freshcook.presentation.common.unitLabel
import com.example.freshcook.presentation.ui.components.FreshCookBottomNavigation
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookCatalogImage
import com.example.freshcook.presentation.ui.components.FreshCookPortionStepper
import com.example.freshcook.presentation.ui.components.FreshCookScreenState
import com.example.freshcook.presentation.ui.components.FreshCookStatePanel
import com.example.freshcook.presentation.ui.components.FreshCookTab
import com.example.freshcook.presentation.ui.components.FreshCookTopAppBar
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun RecipeDetailsScreen(
    state: RecipeDetailsUiState,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onProfileClick: () -> Unit,
    onBack: () -> Unit,
    onTabSelected: (FreshCookTab) -> Unit,
    onPortionsChange: (Int) -> Unit,
    onAddToPlan: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {},
) {
    val recipe = (state as? RecipeDetailsUiState.Content)?.recipe
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = snackbarHost,
        topBar = {
            FreshCookTopAppBar(
                title = recipe?.title ?: "Детали рецепта",
                subtitle = recipe?.let { "${it.baseServings} порц. · ${it.ingredients.size} ингредиентов" }.orEmpty(),
                darkTheme = darkTheme,
                onThemeChange = onThemeChange,
                onBackClick = onBack,
                onProfileClick = onProfileClick,
            )
        },
        bottomBar = {
            FreshCookBottomNavigation(
                selectedTab = FreshCookTab.RECIPES,
                enabledTabs = setOf(FreshCookTab.PRODUCTS, FreshCookTab.RECIPES, FreshCookTab.SHOPPING),
                onTabSelected = onTabSelected,
            )
        },
    ) { padding ->
        when (state) {
            RecipeDetailsUiState.Loading -> {
                Column(Modifier.fillMaxSize().padding(padding).padding(22.dp)) {
                    FreshCookStatePanel(state = FreshCookScreenState.LOADING)
                }
            }

            is RecipeDetailsUiState.Error -> {
                Column(Modifier.fillMaxSize().padding(padding).padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    FreshCookStatePanel(state = FreshCookScreenState.ERROR, description = state.message)
                    FreshCookButton(text = "Повторить", onClick = onRetry, modifier = Modifier.fillMaxWidth())
                }
            }

            is RecipeDetailsUiState.Content -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "photo") {
                        FreshCookCatalogImage(
                            imageUrl = state.recipe.imageUrl,
                            contentDescription = state.recipe.title,
                            modifier = Modifier.fillMaxWidth().height(170.dp),
                        )
                    }
                    item(key = "portions") {
                        FreshCookPortionStepper(
                            portions = state.portions,
                            onPortionsChange = onPortionsChange,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item(key = "ingredients-header") { DetailHeading("Ингредиенты") }
                    itemsIndexed(state.recipe.ingredients, key = { index, _ -> "ingredient-$index" }) { _, ingredient ->
                        DetailSurface {
                            Text(ingredient.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text(
                                ingredientAmount(ingredient, state.portions, state.recipe.baseServings),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    item(key = "steps-header") { DetailHeading("Способ приготовления") }
                    if (state.recipe.steps.isEmpty()) {
                        item(key = "no-steps") { Text("Для этого рецепта пока нет описания приготовления") }
                    }
                    itemsIndexed(state.recipe.steps, key = { index, _ -> "step-$index" }) { index, step ->
                        DetailSurface {
                            Text("Шаг ${index + 1}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(step, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    item(key = "add-to-plan") {
                        FreshCookButton(
                            text = "Добавить в план приготовления",
                            onClick = onAddToPlan,
                            isLoading = state.saving,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailHeading(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun DetailSurface(content: @Composable () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape =
            androidx.compose.foundation.shape
                .RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { content() }
    }
}

/** Неоднозначные текстовые меры из API не масштабируются выдуманными коэффициентами. */
internal fun ingredientAmount(
    ingredient: RecipeIngredient,
    portions: Int,
    baseServings: Int,
): String {
    val quantity = ingredient.quantity
    if (quantity == null || ingredient.unit.family == com.example.freshcook.domain.model.UnitFamily.UNRESOLVED) {
        return ingredient.originalMeasureText?.takeIf { it.isNotBlank() } ?: "Количество нужно уточнить"
    }
    if (baseServings <= 0) return "Количество нужно уточнить"
    val scaled =
        quantity
            .multiply(BigDecimal(portions))
            .divide(BigDecimal(baseServings), 3, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
    return "$scaled ${ingredient.unit.unitLabel()}"
}
