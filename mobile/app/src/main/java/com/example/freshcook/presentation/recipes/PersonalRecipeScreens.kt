package com.example.freshcook.presentation.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.usecase.PersonalRecipeIngredientInput
import com.example.freshcook.domain.usecase.PersonalRecipeInput
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.media.PhotoEditorField
import com.example.freshcook.presentation.media.rememberPhotoEditor
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookDialog
import com.example.freshcook.presentation.ui.components.FreshCookIngredientInputRow
import com.example.freshcook.presentation.ui.components.FreshCookPersonalRecipeRow
import com.example.freshcook.presentation.ui.components.FreshCookRemoveFieldAction
import com.example.freshcook.presentation.ui.components.FreshCookScreenState
import com.example.freshcook.presentation.ui.components.FreshCookStatePanel
import com.example.freshcook.presentation.ui.components.FreshCookTab
import com.example.freshcook.presentation.ui.components.FreshCookTextField

/** Renders the my recipes screen from the supplied state and event callbacks. */
@Composable
fun MyRecipesScreen(
    recipes: List<Recipe>,
    loading: Boolean,
    error: String?,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    onAddRecipe: () -> Unit,
    onRetry: () -> Unit,
    snackbarHost: @Composable () -> Unit,
    onTabSelected: (FreshCookTab) -> Unit,
) {
    val texts = LocalResources.current
    FreshCookScreenFrame(
        texts.getString(R.string.my_recipes),
        texts.getString(R.string.retsepty_sozdannye_toboy_i),
        darkTheme,
        onThemeChange,
        onBack,
        selectedTab = FreshCookTab.RECIPES,
        onTabSelected = onTabSelected,
        snackbarHost = snackbarHost,
        content = {
            when {
                loading -> {
                    item { FreshCookStatePanel(FreshCookScreenState.LOADING) }
                }

                error != null -> {
                    item { FreshCookStatePanel(FreshCookScreenState.ERROR, description = error) }
                    item { FreshCookButton(texts.getString(R.string.retry), onRetry, Modifier.fillMaxWidth()) }
                }

                recipes.isEmpty() -> {
                    item {
                        FreshCookStatePanel(
                            state = FreshCookScreenState.EMPTY,
                            title = texts.getString(R.string.svoikh_retseptov_poka_net),
                            description = texts.getString(R.string.sokhrani_pervyy_retsept_chtoby),
                        )
                    }
                }

                else -> {
                    items(recipes.size, key = { recipes[it].id }) { index ->
                        val recipe = recipes[index]
                        FreshCookPersonalRecipeRow(
                            name = recipe.title,
                            description = texts.getString(R.string.portsiy_ingredientov, recipe.baseServings, recipe.ingredients.size),
                            imageUrl = recipe.imageUrl,
                            onClick = { onOpenRecipe(recipe.id) },
                        )
                    }
                }
            }
            item(key = "add-personal-recipe") {
                FreshCookButton(texts.getString(R.string.dobavit_retsept), onAddRecipe, Modifier.fillMaxWidth())
            }
        },
    )
}

/** Renders the add personal recipe screen from the supplied state and event callbacks. */
@Composable
fun AddPersonalRecipeScreen(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onSave: (PersonalRecipeInput) -> Unit,
    saving: Boolean,
    error: String?,
    snackbarHost: @Composable () -> Unit,
    initialRecipe: Recipe? = null,
) {
    val texts = LocalResources.current
    val photo = rememberPhotoEditor(initialRecipe?.id.orEmpty(), initialRecipe?.imageUrl)
    var title by rememberSaveable(initialRecipe?.id) { mutableStateOf(initialRecipe?.title.orEmpty()) }
    var servings by rememberSaveable(initialRecipe?.id) {
        mutableStateOf(initialRecipe?.baseServings?.toString() ?: "1")
    }
    val ingredients =
        rememberSaveable(
            initialRecipe?.id,
            saver =
                listSaver<SnapshotStateList<IngredientField>, String>(
                    save = { list -> list.flatMap { listOf(it.name, it.quantity, it.unit) } },
                    restore = { values -> values.chunked(3).map { IngredientField(it[0], it[1], it[2]) }.toMutableStateList() },
                ),
        ) {
            mutableStateListOf<IngredientField>().apply {
                val source = initialRecipe?.ingredients.orEmpty()
                if (source.isEmpty()) {
                    add(IngredientField())
                } else {
                    addAll(
                        source.map { ingredient ->
                            IngredientField(
                                name = ingredient.name,
                                quantity = ingredient.quantity?.stripTrailingZeros()?.toPlainString() ?: "1",
                                unit =
                                    when (ingredient.unit) {
                                        MeasurementUnit.GRAM -> "г"
                                        MeasurementUnit.KILOGRAM -> "кг"
                                        MeasurementUnit.MILLILITER -> "мл"
                                        MeasurementUnit.LITER -> "л"
                                        else -> "шт."
                                    },
                            )
                        },
                    )
                }
            }
        }
    val steps =
        rememberSaveable(
            initialRecipe?.id,
            saver = listSaver<SnapshotStateList<String>, String>(save = { it.toList() }, restore = { it.toMutableStateList() }),
        ) {
            mutableStateListOf<String>().apply { addAll(initialRecipe?.steps.orEmpty().ifEmpty { listOf("") }) }
        }
    var pendingIngredient by rememberSaveable(initialRecipe?.id) { mutableStateOf<Int?>(null) }
    var pendingStep by rememberSaveable(initialRecipe?.id) { mutableStateOf<Int?>(null) }
    pendingIngredient?.let { index ->
        FreshCookDialog(
            title = texts.getString(R.string.udalit_ingredient),
            confirmText = texts.getString(R.string.delete),
            onDismiss = { pendingIngredient = null },
            onConfirm = {
                if (ingredients.size > 1 && index in ingredients.indices) ingredients.removeAt(index)
                pendingIngredient = null
            },
        ) {
            Text(texts.getString(R.string.ingredient_budet_udalyon_iz))
        }
    }
    pendingStep?.let { index ->
        FreshCookDialog(
            title = texts.getString(R.string.udalit_shag),
            confirmText = texts.getString(R.string.delete),
            onDismiss = { pendingStep = null },
            onConfirm = {
                if (steps.size > 1 && index in steps.indices) steps.removeAt(index)
                pendingStep = null
            },
        ) {
            Text(texts.getString(R.string.shag_prigotovleniya_budet_udalyon))
        }
    }
    val units =
        mapOf(
            "шт." to MeasurementUnit.PIECE,
            "г" to MeasurementUnit.GRAM,
            "кг" to MeasurementUnit.KILOGRAM,
            "мл" to MeasurementUnit.MILLILITER,
            "л" to MeasurementUnit.LITER,
        )
    FreshCookScreenFrame(
        if (initialRecipe == null) texts.getString(R.string.dobavit_retsept) else texts.getString(R.string.izmenit_retsept),
        texts.getString(R.string.retsept_sokhranyaetsya_na_ustroystve),
        darkTheme,
        onThemeChange,
        onBack,
        selectedTab = FreshCookTab.RECIPES,
        snackbarHost = snackbarHost,
        content = {
            item { PhotoEditorField(photo, enabled = !saving) }
            item {
                FreshCookTextField(
                    title,
                    { title = it },
                    texts.getString(R.string.nazvanie_retsepta),
                    placeholder = texts.getString(R.string.naprimer_ovoschnoy_salat),
                )
            }
            item { FreshCookTextField(servings, { servings = it }, texts.getString(R.string.kolichestvo_portsiy)) }
            item {
                Text(texts.getString(R.string.ingredienty), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            items(ingredients.size) { index ->
                val item = ingredients[index]
                FreshCookIngredientInputRow(
                    name = item.name,
                    onNameChange = { ingredients[index] = item.copy(name = it) },
                    quantity = item.quantity,
                    onQuantityChange = { ingredients[index] = item.copy(quantity = it) },
                    unit = item.unit,
                    onUnitChange = { ingredients[index] = item.copy(unit = it) },
                    onRemove =
                        if (ingredients.size > 1) {
                            { pendingIngredient = index }
                        } else {
                            null
                        },
                )
            }
            item {
                FreshCookButton(
                    texts.getString(R.string.dobavit_ingredient),
                    { ingredients.add(IngredientField()) },
                    Modifier.fillMaxWidth(),
                    enabled = ingredients.size < 30,
                    style = FreshCookButtonStyle.SECONDARY,
                )
            }
            item {
                Text(
                    texts.getString(R.string.shagi_prigotovleniya),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            items(steps.size) { index ->
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    FreshCookTextField(
                        value = steps[index],
                        onValueChange = { steps[index] = it },
                        label = texts.getString(R.string.shag, index + 1),
                        placeholder = texts.getString(R.string.opishi_deystvie),
                        singleLine = false,
                    )
                    if (steps.size > 1) {
                        FreshCookRemoveFieldAction(texts.getString(R.string.udalit_shag_2), { pendingStep = index })
                    }
                }
            }
            item {
                FreshCookButton(
                    texts.getString(R.string.dobavit_shag),
                    { steps.add("") },
                    Modifier.fillMaxWidth(),
                    enabled = steps.size < 30,
                    style = FreshCookButtonStyle.SECONDARY,
                )
            }
            if (error != null) {
                item {
                    Text(error, modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.error)
                }
            }
            item {
                FreshCookButton(
                    text =
                        if (initialRecipe == null) texts.getString(R.string.sokhranit_retsept) else texts.getString(R.string.save_changes),
                    onClick = {
                        onSave(
                            PersonalRecipeInput(
                                title = title,
                                servings = servings,
                                ingredients =
                                    ingredients.map {
                                        PersonalRecipeIngredientInput(it.name, it.quantity, units.getValue(it.unit))
                                    },
                                steps = steps.toList(),
                                imageUri = photo.imageUri,
                                recipeId = initialRecipe?.id,
                            ),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !photo.busy,
                    isLoading = saving,
                )
            }
        },
    )
}
