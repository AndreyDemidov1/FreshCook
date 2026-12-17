package com.example.freshcook.presentation.navigation

import kotlinx.serialization.Serializable

/** Типизированные маршруты: передаём ID рецепта, а не весь объект. */
@Serializable
data object ProductsRoute

/** Type-safe navigation destination for all products. */
@Serializable
data object AllProductsRoute

/** Type-safe navigation destination for recipes. */
@Serializable
data object RecipesRoute

/** Type-safe navigation destination for recipe details. */
@Serializable
data class RecipeDetailsRoute(
    val recipeId: String,
)

/** Type-safe navigation destination for shopping. */
@Serializable
data object ShoppingRoute

/** Type-safe navigation destination for calendar. */
@Serializable
data object CalendarRoute

/** Type-safe navigation destination for meal plan. */
@Serializable
data object MealPlanRoute

/** Type-safe navigation destination for product details. */
@Serializable
data class ProductDetailsRoute(
    val batchId: String,
)

/** Type-safe navigation destination for add product. */
@Serializable
data object AddProductRoute

/** Type-safe navigation destination for edit product. */
@Serializable
data class EditProductRoute(
    val batchId: String,
)

/** Type-safe navigation destination for profile. */
@Serializable
data object ProfileRoute

/** Type-safe navigation destination for login. */
@Serializable
data object LoginRoute

/** Type-safe navigation destination for register. */
@Serializable
data object RegisterRoute

/** Type-safe navigation destination for recover. */
@Serializable
data object RecoverRoute

/** Type-safe navigation destination for check email. */
@Serializable
data class CheckEmailRoute(
    val recovery: Boolean = false,
    val email: String = "",
)

/** Type-safe navigation destination for edit profile. */
@Serializable
data object EditProfileRoute

/** Type-safe navigation destination for security. */
@Serializable
data object SecurityRoute

/** Type-safe navigation destination for settings. */
@Serializable
data object SettingsRoute

/** Type-safe navigation destination for product categories. */
@Serializable
data object ProductCategoriesRoute

/** Type-safe navigation destination for product category. */
@Serializable
data class ProductCategoryRoute(
    val categoryId: String,
)

/** Type-safe navigation destination for my recipes. */
@Serializable
data object MyRecipesRoute

/** Type-safe navigation destination for add personal recipe. */
@Serializable
data object AddPersonalRecipeRoute

/** Type-safe navigation destination for edit personal recipe. */
@Serializable
data class EditPersonalRecipeRoute(
    val recipeId: String,
)

/** Type-safe navigation destination for barcode scanner. */
@Serializable
data object BarcodeScannerRoute

/** Type-safe navigation destination for barcode result. */
@Serializable
data class BarcodeResultRoute(
    val gtin: String,
)

/** Type-safe navigation destination for add scanned product. */
@Serializable
data class AddScannedProductRoute(
    val gtin: String,
    val productName: String,
)

/** Type-safe navigation destination for sync overview. */
@Serializable
data object SyncOverviewRoute
