package com.example.freshcook.presentation.navigation

import kotlinx.serialization.Serializable

/** Типизированные маршруты: передаём ID рецепта, а не весь объект. */
@Serializable
data object ProductsRoute

@Serializable
data object AllProductsRoute

@Serializable
data object RecipesRoute

@Serializable
data class RecipeDetailsRoute(
    val recipeId: String,
)

@Serializable
data object ShoppingRoute

@Serializable
data object CalendarRoute

@Serializable
data object MealPlanRoute

@Serializable
data class ProductDetailsRoute(
    val batchId: String,
)

@Serializable
data object AddProductRoute

@Serializable
data class EditProductRoute(
    val batchId: String,
)

@Serializable
data object ProfileRoute

@Serializable
data object LoginRoute

@Serializable
data object RegisterRoute

@Serializable
data object RecoverRoute

@Serializable
data class CheckEmailRoute(
    val recovery: Boolean = false,
    val email: String = "",
)

@Serializable
data object EditProfileRoute

@Serializable
data object SecurityRoute

@Serializable
data object SettingsRoute

@Serializable
data object ProductCategoriesRoute

@Serializable
data class ProductCategoryRoute(
    val categoryId: String,
)

@Serializable
data object MyRecipesRoute

@Serializable
data object AddPersonalRecipeRoute

@Serializable
data class EditPersonalRecipeRoute(
    val recipeId: String,
)

@Serializable
data object BarcodeScannerRoute

@Serializable
data class BarcodeResultRoute(
    val gtin: String,
)

@Serializable
data class AddScannedProductRoute(
    val gtin: String,
    val productName: String,
)

@Serializable
data object SyncOverviewRoute
