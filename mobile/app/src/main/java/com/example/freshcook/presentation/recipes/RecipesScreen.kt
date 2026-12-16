package com.example.freshcook.presentation.recipes

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.presentation.common.FreshCookAdaptiveScaffold
import com.example.freshcook.presentation.common.dismissKeyboardOnTap
import com.example.freshcook.presentation.ui.components.FreshCookBottomNavigation
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookRecipeCard
import com.example.freshcook.presentation.ui.components.FreshCookScreenState
import com.example.freshcook.presentation.ui.components.FreshCookStatePanel
import com.example.freshcook.presentation.ui.components.FreshCookTab
import com.example.freshcook.presentation.ui.components.FreshCookTextField
import com.example.freshcook.presentation.ui.components.FreshCookTopAppBar

/** Renders the recipes screen from the supplied state and event callbacks. */
@Composable
fun RecipesScreen(
    state: RecipesUiState,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onProfileClick: () -> Unit,
    onTabSelected: (FreshCookTab) -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {},
    onMyRecipes: () -> Unit = {},
    onRetrySaved: () -> Unit = {},
) {
    val texts = LocalResources.current
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val requestSearch = {
        focusManager.clearFocus()
        keyboard?.hide()
        onSearch()
    }
    val hasSearchResults = state.searched && state.results.isNotEmpty()
    val showStatusPanel =
        state.searching || (state.searchError == null && state.saved.isEmpty() && !hasSearchResults)

    FreshCookAdaptiveScaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = snackbarHost,
        topBar = {
            FreshCookTopAppBar(
                title = texts.getString(R.string.chto_prigotovit),
                subtitle = texts.getString(R.string.retsepty_iz_kataloga_i),
                darkTheme = darkTheme,
                onThemeChange = onThemeChange,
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
        LazyColumn(
            modifier = Modifier.fillMaxSize().dismissKeyboardOnTap().padding(padding),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "personal-actions") {
                FreshCookButton(
                    texts.getString(R.string.my_recipes),
                    onMyRecipes,
                    Modifier.fillMaxWidth(),
                    style = FreshCookButtonStyle.SECONDARY,
                )
            }
            item(key = "search") {
                FreshCookTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    label = "",
                    placeholder = texts.getString(R.string.nayti_retsept),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    onImeAction = onSearch,
                    leadingIcon = {
                        IconButton(
                            onClick = requestSearch,
                            enabled = !state.searching,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_search),
                                contentDescription = texts.getString(R.string.search_recipes),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                )
            }
            state.searchError?.let { message ->
                item(key = "search-error") {
                    FreshCookStatePanel(
                        state = if (state.searchOffline) FreshCookScreenState.OFFLINE else FreshCookScreenState.ERROR,
                        title = texts.getString(R.string.ne_udalos_nayti_retsepty),
                        description = message,
                    )
                    FreshCookButton(texts.getString(R.string.retry), requestSearch, Modifier.fillMaxWidth().padding(top = 12.dp))
                }
            }
            if (showStatusPanel) {
                item(key = "recipes-status") {
                    val status =
                        when {
                            state.searching -> RecipesStatus.SEARCHING
                            state.loadingSaved -> RecipesStatus.LOADING_SAVED
                            state.savedError != null -> RecipesStatus.ERROR
                            state.searched -> RecipesStatus.NO_RESULTS
                            else -> RecipesStatus.EMPTY
                        }
                    Crossfade(
                        targetState = status,
                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                        label = "recipes-status",
                    ) { current ->
                        when (current) {
                            RecipesStatus.SEARCHING -> {
                                FreshCookStatePanel(
                                    state = FreshCookScreenState.LOADING,
                                    title = texts.getString(R.string.ischem_retsepty),
                                    description = texts.getString(R.string.proveryaem_katalog_retseptov),
                                )
                            }

                            RecipesStatus.LOADING_SAVED -> {
                                FreshCookStatePanel(
                                    state = FreshCookScreenState.LOADING,
                                    title = texts.getString(R.string.zagruzhaem_retsepty),
                                    description = texts.getString(R.string.chitaem_sokhranyonnye_dannye),
                                )
                            }

                            RecipesStatus.ERROR -> {
                                FreshCookStatePanel(
                                    state = FreshCookScreenState.ERROR,
                                    title = texts.getString(R.string.ne_udalos_zagruzit_sokhranyonnye),
                                    description = state.savedError.orEmpty(),
                                )
                                FreshCookButton(texts.getString(R.string.retry), onRetrySaved, Modifier.fillMaxWidth().padding(top = 12.dp))
                            }

                            RecipesStatus.NO_RESULTS -> {
                                FreshCookStatePanel(
                                    state = FreshCookScreenState.EMPTY,
                                    title = texts.getString(R.string.retsepty_ne_naydeny),
                                    description = texts.getString(R.string.poprobuy_izmenit_zapros_ili),
                                )
                            }

                            RecipesStatus.EMPTY -> {
                                FreshCookStatePanel(
                                    state = FreshCookScreenState.EMPTY,
                                    title = texts.getString(R.string.retseptov_poka_net),
                                    description = texts.getString(R.string.naydi_retsept_v_kataloge),
                                )
                            }
                        }
                    }
                }
            }
            if (state.savedError != null && !state.loadingSaved && !showStatusPanel) {
                item(key = "saved-error") {
                    FreshCookStatePanel(
                        state = FreshCookScreenState.ERROR,
                        title = texts.getString(R.string.ne_udalos_zagruzit_sokhranyonnye),
                        description = state.savedError,
                    )
                    FreshCookButton(texts.getString(R.string.retry), onRetrySaved, Modifier.fillMaxWidth().padding(top = 12.dp))
                }
            }
            if (state.searched && state.results.isEmpty() && state.saved.isNotEmpty()) {
                item(key = "no-results") {
                    Text(texts.getString(R.string.po_zaprosu_retsepty_ne), style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (hasSearchResults) {
                item(key = "results-title") { SectionTitle(texts.getString(R.string.rezultaty_poiska)) }
                items(state.results, key = { "result-${it.id}" }) { summary ->
                    FreshCookRecipeCard(
                        name = summary.title,
                        cookingMinutes = 0,
                        servings = 0,
                        availableIngredients = 0,
                        totalIngredients = 0,
                        imageUrl = summary.imageUrl,
                        onClick = { onOpenRecipe(summary.id) },
                    )
                }
            }
            if (state.saved.isNotEmpty()) {
                item(key = "saved-title") { SectionTitle(texts.getString(R.string.sokhranyonnye_retsepty)) }
                items(state.saved, key = { "saved-${it.id}" }) { recipe ->
                    FreshCookRecipeCard(
                        name = recipe.title,
                        cookingMinutes = 0,
                        servings = recipe.baseServings,
                        availableIngredients = 0,
                        totalIngredients = recipe.ingredients.size,
                        imageUrl = recipe.imageUrl,
                        onClick = { onOpenRecipe(recipe.id) },
                    )
                }
            }
        }
    }
}

/** Status values used for recipes. */
private enum class RecipesStatus {
    EMPTY,
    LOADING_SAVED,
    SEARCHING,
    NO_RESULTS,
    ERROR,
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(vertical = 5.dp),
    )
}
