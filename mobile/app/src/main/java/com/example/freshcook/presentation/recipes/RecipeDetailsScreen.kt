package com.example.freshcook.presentation.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.domain.model.RecipeIngredient
import com.example.freshcook.presentation.common.FreshCookAdaptiveScaffold
import com.example.freshcook.presentation.common.russianPlural
import com.example.freshcook.presentation.common.unitLabel
import com.example.freshcook.presentation.ui.components.FreshCookBannerStyle
import com.example.freshcook.presentation.ui.components.FreshCookBottomNavigation
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookCatalogImage
import com.example.freshcook.presentation.ui.components.FreshCookDetailImageScale
import com.example.freshcook.presentation.ui.components.FreshCookDialog
import com.example.freshcook.presentation.ui.components.FreshCookInfoBanner
import com.example.freshcook.presentation.ui.components.FreshCookPortionStepper
import com.example.freshcook.presentation.ui.components.FreshCookScreenState
import com.example.freshcook.presentation.ui.components.FreshCookStatePanel
import com.example.freshcook.presentation.ui.components.FreshCookTab
import com.example.freshcook.presentation.ui.components.FreshCookTopAppBar
import java.math.BigDecimal
import java.math.RoundingMode

/** Renders the recipe details screen from the supplied state and event callbacks. */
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
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {},
    deleting: Boolean = false,
) {
    val texts = LocalResources.current
    val content = state as? RecipeDetailsUiState.Content
    val recipe = content?.recipe
    val isPersonal = recipe?.id?.startsWith("personal:") == true
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    if (confirmDelete && isPersonal) {
        FreshCookDialog(
            title = texts.getString(R.string.udalit_svoy_retsept),
            confirmText = texts.getString(R.string.delete),
            onDismiss = { confirmDelete = false },
            onConfirm = {
                confirmDelete = false
                onDelete()
            },
        ) {
            Text(texts.getString(R.string.retsept_budet_udalyon_s))
        }
    }
    FreshCookAdaptiveScaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = snackbarHost,
        topBar = {
            FreshCookTopAppBar(
                title = recipe?.title ?: texts.getString(R.string.detali_retsepta),
                subtitle =
                    content
                        ?.let {
                            val count = it.recipe.ingredients.size
                            val portions = it.portions
                            val planLabel = if (it.savedPortions != null) texts.getString(R.string.v_plane) else ""
                            texts.getString(
                                R.string.ports,
                                portions,
                                count,
                                russianPlural(
                                    count,
                                    texts.getString(R.string.ingredient_one),
                                    texts.getString(R.string.ingredient_few),
                                    texts.getString(R.string.ingredient_many),
                                ),
                                planLabel,
                            )
                        }.orEmpty(),
                darkTheme = darkTheme,
                onThemeChange = onThemeChange,
                onBackClick = onBack,
                onProfileClick = onProfileClick,
            )
        },
        bottomBar = {
            FreshCookBottomNavigation(
                selectedTab = FreshCookTab.RECIPES,
                enabledTabs = FreshCookTab.entries.toSet(),
                onTabSelected = onTabSelected,
            )
        },
    ) { padding ->
        when (state) {
            RecipeDetailsUiState.Loading -> {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(22.dp),
                ) {
                    FreshCookStatePanel(state = FreshCookScreenState.LOADING)
                }
            }

            is RecipeDetailsUiState.Error -> {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    FreshCookStatePanel(
                        state = FreshCookScreenState.ERROR,
                        title = texts.getString(R.string.ne_udalos_zagruzit_retsept),
                        description = state.message,
                    )
                    FreshCookButton(text = texts.getString(R.string.retry), onClick = onRetry, modifier = Modifier.fillMaxWidth())
                }
            }

            is RecipeDetailsUiState.Content -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "photo") {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (isPersonal) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                ) {
                                    IconButton(onClick = onEdit, enabled = !state.saving && !deleting) {
                                        Icon(
                                            painterResource(R.drawable.ic_pencil),
                                            contentDescription = texts.getString(R.string.edit_recipe),
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    IconButton(onClick = { confirmDelete = true }, enabled = !deleting && !state.saving) {
                                        Icon(
                                            painterResource(R.drawable.ic_trash),
                                            contentDescription = texts.getString(R.string.delete_recipe),
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                            FreshCookCatalogImage(
                                imageUrl = state.recipe.imageUrl,
                                contentDescription = state.recipe.title,
                                modifier = Modifier.fillMaxWidth().height(200.dp),
                                contentScale = FreshCookDetailImageScale,
                                imagePadding = 8.dp,
                                placeholderTint = MaterialTheme.colorScheme.primary,
                                allowFullscreen = true,
                            )
                        }
                    }
                    item(key = "portions") {
                        FreshCookPortionStepper(
                            portions = state.portions,
                            onPortionsChange = onPortionsChange,
                            enabled = !state.saving && !deleting,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (state.savedPortions != null && state.savedPortions != state.portions) {
                        item(key = "unsaved-portions") {
                            Text(
                                texts.getString(R.string.v_plane_sokhrani_izmeneniya, state.savedPortions),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    item(key = "ingredients-header") { DetailHeading(texts.getString(R.string.ingredienty)) }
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
                    item(key = "steps-header") { DetailHeading(texts.getString(R.string.sposob_prigotovleniya)) }
                    if (state.recipe.steps.isEmpty()) {
                        item(key = "no-steps") { Text(texts.getString(R.string.dlya_etogo_retsepta_poka)) }
                    }
                    itemsIndexed(state.recipe.steps, key = { index, _ -> "step-$index" }) { index, step ->
                        DetailSurface {
                            Text(
                                texts.getString(R.string.shag, index + 1),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(step, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    val unresolved =
                        state.recipe.ingredients.filter {
                            it.quantity == null ||
                                it.unit.family == com.example.freshcook.domain.model.UnitFamily.UNRESOLVED
                        }
                    if (unresolved.isNotEmpty()) {
                        item(key = "measure-warning") {
                            FreshCookInfoBanner(
                                title = texts.getString(R.string.pokupki_potrebuyut_utochneniya),
                                description =
                                    texts.getString(R.string.retsept_mozhno_sokhranit_v) +
                                        texts.getString(R.string.poka_neodnoznachny, unresolved.take(3).joinToString { it.name }),
                                style = FreshCookBannerStyle.INFO,
                            )
                        }
                    }
                    item(key = "add-to-plan") {
                        FreshCookButton(
                            text =
                                if (state.savedPortions == null) {
                                    texts.getString(R.string.dobavit_v_plan_prigotovleniya)
                                } else {
                                    texts.getString(R.string.save_changes)
                                },
                            enabled = !deleting,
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
