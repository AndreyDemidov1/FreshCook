package com.example.freshcook.presentation.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.espresso.Espresso.closeSoftKeyboard
import com.example.freshcook.R
import com.example.freshcook.di.TestStockRepository
import com.example.freshcook.domain.model.AppThemeMode
import com.example.freshcook.domain.model.AuthUser
import com.example.freshcook.domain.model.BuiltInProductCategories
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.model.UserSettings
import com.example.freshcook.presentation.account.EditProfileScreen
import com.example.freshcook.presentation.account.EmailCodeScreen
import com.example.freshcook.presentation.account.EmailCodeStage
import com.example.freshcook.presentation.account.EmailCodeState
import com.example.freshcook.presentation.account.LoginScreen
import com.example.freshcook.presentation.account.ProfileScreen
import com.example.freshcook.presentation.account.RecoverScreen
import com.example.freshcook.presentation.account.RegisterScreen
import com.example.freshcook.presentation.account.SecurityScreen
import com.example.freshcook.presentation.account.SettingsScreen
import com.example.freshcook.presentation.account.SyncOverviewScreen
import com.example.freshcook.presentation.calendar.CalendarScreen
import com.example.freshcook.presentation.calendar.MealPlanScreen
import com.example.freshcook.presentation.calendar.PlannedRecipe
import com.example.freshcook.presentation.products.AddProductScreen
import com.example.freshcook.presentation.products.EditProductScreen
import com.example.freshcook.presentation.products.ProductCategoriesScreen
import com.example.freshcook.presentation.products.ProductDetailsScreen
import com.example.freshcook.presentation.products.ProductDetailsUiState
import com.example.freshcook.presentation.products.ProductsScreen
import com.example.freshcook.presentation.products.ProductsUiState
import com.example.freshcook.presentation.products.ProductsViewModel
import com.example.freshcook.presentation.products.stockToUiState
import com.example.freshcook.presentation.recipes.AddPersonalRecipeScreen
import com.example.freshcook.presentation.recipes.MyRecipesScreen
import com.example.freshcook.presentation.recipes.RecipeDetailsScreen
import com.example.freshcook.presentation.recipes.RecipeDetailsUiState
import com.example.freshcook.presentation.recipes.RecipesScreen
import com.example.freshcook.presentation.recipes.RecipesUiState
import com.example.freshcook.presentation.scanner.BarcodeLookupState
import com.example.freshcook.presentation.scanner.BarcodeResultScreen
import com.example.freshcook.presentation.scanner.BarcodeScannerScreen
import com.example.freshcook.presentation.shopping.ShoppingScreen
import com.example.freshcook.presentation.shopping.ShoppingUiState
import com.example.freshcook.presentation.ui.theme.FreshCookTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject

/** Screen-level regression tests using real Compose semantics and isolated DI fixtures. */
@HiltAndroidTest
class FreshCookScreenTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Inject
    lateinit var stock: TestStockRepository

    private val failure = "Тестовая ошибка"
    private val user = AuthUser("test-user", "test@example.com", "Анна")
    private val recipe = Recipe("test-recipe", "Тестовый салат", 2, emptyList(), listOf("Смешать"))
    private val entry =
        StockEntry(
            Product("test-product", "Тестовое молоко", "local:dairy"),
            StockBatch(
                "test-batch",
                "test-product",
                BigDecimal.ONE,
                MeasurementUnit.PIECE,
                LocalDate.now().plusDays(5),
                "fridge",
            ),
        )

    @Before
    fun inject() {
        hiltRule.inject()
    }

    private fun render(content: @Composable () -> Unit) {
        composeRule.setContent { FreshCookTheme(darkTheme = false) { content() } }
    }

    private fun text(id: Int) = composeRule.activity.getString(id)

    private fun visible(id: Int) = visibleText(text(id))

    private fun visibleText(value: String): androidx.compose.ui.test.SemanticsNodeInteraction {
        val node = composeRule.onNodeWithText(value)
        if (!node.isDisplayed()) {
            if (composeRule.onAllNodesWithText(value).fetchSemanticsNodes().isNotEmpty()) {
                node.performScrollTo()
            } else {
                composeRule.onNode(hasScrollAction() and !hasAnyAncestor(hasScrollAction())).performScrollToNode(hasText(value))
            }
        }
        return node.assertIsDisplayed()
    }

    private fun click(id: Int) {
        visible(id).performClick()
    }

    @Test
    fun loginOffersRegistration() {
        var clicked = false
        render { LoginScreen(false, {}, {}, { _, _ -> }, { clicked = true }, {}, false, emptyMap(), {}) }
        click(R.string.create_account)
        composeRule.runOnIdle { assertTrue(clicked) }
    }

    @Test
    fun loginShowsRequestFailure() {
        var retried = false
        render {
            LoginScreen(
                false,
                {},
                {},
                { _, _ -> retried = true },
                {},
                {},
                false,
                emptyMap(),
                {},
                requestError = failure,
            )
        }
        click(R.string.retry)
        composeRule.runOnIdle { assertTrue(retried) }
    }

    @Test
    fun registrationDisplaysInvalidName() {
        render { RegisterScreen(false, {}, {}, { _, _, _ -> }, false, mapOf("name" to failure), {}) }
        visibleText(failure)
    }

    @Test
    fun registrationOffersReturnToLogin() {
        var clicked = false
        render { RegisterScreen(false, {}, { clicked = true }, { _, _, _ -> }, false, emptyMap(), {}) }
        click(R.string.uzhe_est_akkaunt)
        composeRule.runOnIdle { assertTrue(clicked) }
    }

    @Test
    fun recoveryRequestsCode() {
        var requested = ""
        render { RecoverScreen(false, {}, {}, { requested = it }, false, emptyMap(), {}) }
        composeRule.onNode(hasSetTextAction()).performTextInput(user.email)
        closeSoftKeyboard()
        click(R.string.send_code)
        composeRule.runOnIdle { assertEquals(user.email, requested) }
    }

    @Test
    fun recoveryShowsInvalidEmail() {
        render { RecoverScreen(false, {}, {}, {}, false, mapOf("email" to failure), {}) }
        visibleText(failure)
    }

    @Test
    fun profileGuestCanSignIn() {
        var clicked = false
        render { ProfileScreen(null, false, {}, {}, { clicked = true }, {}, {}, {}, {}, {}, false, {}) }
        click(R.string.voyti_v_akkaunt)
        composeRule.runOnIdle { assertTrue(clicked) }
    }

    @Test
    fun profileSessionErrorOffersRetry() {
        var retried = false
        render {
            ProfileScreen(
                null,
                false,
                {},
                {},
                {},
                {},
                {},
                {},
                {},
                {},
                false,
                {},
                sessionError = failure,
                onRetrySession = { retried = true },
            )
        }
        click(R.string.retry)
        composeRule.runOnIdle { assertTrue(retried) }
    }

    @Test
    fun editProfileShowsNameError() {
        render { EditProfileScreen(user, false, {}, {}, {}, false, mapOf("name" to failure), {}) }
        visibleText(failure)
    }

    @Test
    fun editProfileSavesExistingName() {
        var name = ""
        render { EditProfileScreen(user, false, {}, {}, { name = it }, false, emptyMap(), {}) }
        click(R.string.sokhranit_imya)
        composeRule.runOnIdle { assertEquals(user.displayName, name) }
    }

    @Test
    fun securityCanRequestPasswordReset() {
        var email = ""
        render { SecurityScreen(user, false, {}, {}, { email = it }, {}, false, {}) }
        click(R.string.otpravit_pismo)
        composeRule.runOnIdle { assertEquals(user.email, email) }
    }

    @Test
    fun securityRetriesRecoveryAfterFailure() {
        var email = ""
        render { SecurityScreen(user, false, {}, {}, { email = it }, {}, false, {}, recoveryError = failure) }
        click(R.string.retry)
        composeRule.runOnIdle { assertEquals(user.email, email) }
    }

    @Test
    fun confirmedEmailReturnsToLogin() {
        var clicked = false
        render {
            EmailCodeScreen(
                EmailCodeState(stage = EmailCodeStage.CONFIRMED, email = user.email),
                false,
                {},
                {},
                {},
                {},
                {},
                { _, _ -> },
                { clicked = true },
                {},
            )
        }
        click(R.string.pereyti_ko_vkhodu)
        composeRule.runOnIdle { assertTrue(clicked) }
    }

    @Test
    fun emailCodeShowsErrorAndDisablesEmptyCode() {
        render {
            EmailCodeScreen(
                EmailCodeState(email = user.email, fieldErrors = mapOf("code" to failure)),
                false,
                {},
                {},
                {},
                {},
                {},
                { _, _ -> },
                {},
                {},
            )
        }
        visibleText(failure)
        visible(R.string.confirm).assertIsNotEnabled()
    }

    @Test
    fun settingsChangesTheme() {
        var mode = AppThemeMode.SYSTEM
        render { SettingsScreen(UserSettings(), false, {}, {}, { mode = it }, {}, {}) }
        click(R.string.tyomnaya)
        composeRule.runOnIdle { assertEquals(AppThemeMode.DARK, mode) }
    }

    @Test
    fun syncReportsLocalOnlyStorage() {
        render { SyncOverviewScreen(2, 1, false, false, {}, {}, {}) }
        visible(R.string.oblachnaya_sinkhronizatsiya_eschyo_ne)
        visibleText(
            composeRule.activity.getString(
                R.string.local_data_summary,
                2,
                composeRule.activity.getString(R.string.stock_batch_few),
                1,
                composeRule.activity.getString(R.string.saved_recipe_one),
            ),
        )
    }

    @Test
    fun calendarOpensMealPlan() {
        var clicked = false
        render { CalendarScreen(emptyList(), false, {}, {}, {}, { clicked = true }, {}) }
        click(R.string.meal_plan)
        composeRule.runOnIdle { assertTrue(clicked) }
    }

    @Test
    fun mealPlanOpensShopping() {
        var clicked = false
        render { MealPlanScreen(emptyList(), false, {}, {}, {}, {}, {}, {}, { clicked = true }, {}) }
        click(R.string.otkryt_spisok_pokupok)
        composeRule.runOnIdle { assertTrue(clicked) }
    }

    @Test
    fun productsOffersRetry() {
        var clicked = false
        render {
            ProductsScreen(
                ProductsUiState.Error(failure),
                false,
                false,
                {},
                {},
                {},
                { clicked = true },
                {},
                {},
                {},
            )
        }
        visibleText(failure)
        click(R.string.retry)
        composeRule.runOnIdle { assertTrue(clicked) }
    }

    @Test
    fun categoryCanBeSelected() {
        var selected = ""
        val category = BuiltInProductCategories.entries.first()
        render {
            ProductCategoriesScreen(
                stockToUiState(listOf(entry), LocalDate.now()),
                false,
                {},
                {},
                { selected = it },
                {},
            )
        }
        visibleText(category.name).performClick()
        composeRule.runOnIdle { assertEquals(category.id, selected) }
    }

    @Test
    fun categoriesDisplayFailure() {
        render { ProductCategoriesScreen(ProductsUiState.Error(failure), false, {}, {}, {}, {}) }
        visibleText(failure)
    }

    @Test
    fun productDetailsShowsMissingProduct() {
        render { ProductDetailsScreen(ProductDetailsUiState.NotFound, false, {}, {}, {}, {}, {}) }
        visible(R.string.produkt_ne_nayden)
    }

    @Test
    fun productDetailsShowsStoredProduct() {
        render { ProductDetailsScreen(ProductDetailsUiState.Content(entry), false, {}, {}, {}, {}, {}) }
        visibleText(entry.product.name)
    }

    @Test
    fun addProductShowsValidationError() {
        render {
            AddProductScreen(
                false,
                {},
                {},
                {},
                {},
                { _, _, _, _, _, _, _, _, _ -> },
                false,
                mapOf("name" to failure),
                {},
            )
        }
        visibleText(failure)
    }

    @Test
    fun addProductOpensBarcodeScanner() {
        var clicked = false
        render {
            AddProductScreen(
                false,
                {},
                {},
                {},
                {},
                { _, _, _, _, _, _, _, _, _ -> },
                false,
                emptyMap(),
                {},
                onScanClick = { clicked = true },
            )
        }
        click(R.string.skanirovat_ili_vvesti_shtrikhkod)
        composeRule.runOnIdle { assertTrue(clicked) }
    }

    @Test
    fun editProductDisplaysValidationError() {
        render {
            EditProductScreen(
                entry,
                false,
                {},
                {},
                { _, _, _, _, _, _, _, _, _ -> },
                false,
                mapOf("name" to failure),
                {},
            )
        }
        visibleText(failure)
    }

    @Test
    fun editProductSavesExistingName() {
        var name = ""
        render {
            EditProductScreen(
                entry,
                false,
                {},
                {},
                { value, _, _, _, _, _, _, _, _ -> name = value },
                false,
                emptyMap(),
                {},
            )
        }
        click(R.string.save_changes)
        composeRule.runOnIdle { assertEquals(entry.product.name, name) }
    }

    @Test
    fun recipeCatalogOpensPersonalRecipes() {
        var clicked = false
        render {
            RecipesScreen(
                RecipesUiState(loadingSaved = false),
                false,
                {},
                {},
                {},
                {},
                {},
                {},
                onMyRecipes = { clicked = true },
            )
        }
        click(R.string.my_recipes)
        composeRule.runOnIdle { assertTrue(clicked) }
    }

    @Test
    fun recipeSearchShowsError() {
        render {
            RecipesScreen(
                RecipesUiState(loadingSaved = false, searchError = failure),
                false,
                {},
                {},
                {},
                {},
                {},
                {},
            )
        }
        visibleText(failure)
    }

    @Test
    fun recipeDetailsDisplaysRecipe() {
        render { RecipeDetailsScreen(RecipeDetailsUiState.Content(recipe, 2), false, {}, {}, {}, {}, {}, {}, {}) }
        visibleText(recipe.title)
    }

    @Test
    fun recipeDetailsOffersRetry() {
        var clicked = false
        render {
            RecipeDetailsScreen(
                RecipeDetailsUiState.Error(failure),
                false,
                {},
                {},
                {},
                {},
                {},
                {},
                { clicked = true },
            )
        }
        visibleText(failure)
        click(R.string.retry)
        composeRule.runOnIdle { assertTrue(clicked) }
    }

    @Test
    fun personalRecipesOffersAdd() {
        var clicked = false
        render { MyRecipesScreen(emptyList(), false, null, false, {}, {}, {}, { clicked = true }, {}, {}, {}) }
        click(R.string.dobavit_retsept)
        composeRule.runOnIdle { assertTrue(clicked) }
    }

    @Test
    fun personalRecipesShowsError() {
        render { MyRecipesScreen(emptyList(), false, failure, false, {}, {}, {}, {}, {}, {}, {}) }
        visibleText(failure)
    }

    @Test
    fun personalRecipeEditorShowsError() {
        render { AddPersonalRecipeScreen(false, {}, {}, {}, false, failure, {}) }
        visibleText(failure)
    }

    @Test
    fun personalRecipeEditorShowsEditTitle() {
        render { AddPersonalRecipeScreen(false, {}, {}, {}, false, null, {}, initialRecipe = recipe) }
        visible(R.string.izmenit_retsept)
    }

    @Test
    fun shoppingOpensManualEntry() {
        render {
            ShoppingScreen(
                ShoppingUiState(loading = false),
                false,
                {},
                {},
                {},
                { _, _, _ -> },
                { _, _ -> },
                {},
                {},
            )
        }
        click(R.string.dobavit_vruchnuyu)
        composeRule.onNodeWithText(text(R.string.dobavit_pokupku)).assertIsDisplayed()
    }

    @Test
    fun shoppingShowsError() {
        render {
            ShoppingScreen(
                ShoppingUiState(loading = false, error = failure),
                false,
                {},
                {},
                {},
                { _, _, _ -> },
                { _, _ -> },
                {},
                {},
            )
        }
        visibleText(failure)
    }

    @Test
    fun barcodeScannerAcceptsValidCode() {
        var code = ""
        render { BarcodeScannerScreen(false, {}, {}, { code = it }, {}) }
        composeRule.onNode(hasSetTextAction()).performTextInput("4006381333931")
        closeSoftKeyboard()
        click(R.string.proverit_shtrikhkod)
        composeRule.runOnIdle { assertEquals("4006381333931", code) }
    }

    @Test
    fun barcodeScannerRejectsInvalidCode() {
        render { BarcodeScannerScreen(false, {}, {}, {}, {}) }
        composeRule.onNode(hasSetTextAction()).performTextInput("123")
        closeSoftKeyboard()
        visible(R.string.proverit_shtrikhkod).assertIsNotEnabled()
    }

    @Test
    fun barcodeResultAddsFoundProduct() {
        var name = ""
        render {
            BarcodeResultScreen(
                "4006381333931",
                BarcodeLookupState.Found(entry.product),
                false,
                {},
                {},
                {},
                { _, value, _ -> name = value },
                {},
            )
        }
        click(R.string.dobavit_v_zapasy)
        composeRule.runOnIdle { assertEquals(entry.product.name, name) }
    }

    @Test
    fun barcodeResultOffersManualFallback() {
        var code = ""
        render {
            BarcodeResultScreen(
                "4006381333931",
                BarcodeLookupState.Unavailable(failure),
                false,
                {},
                {},
                {},
                { value, _, _ -> code = value },
                {},
            )
        }
        visibleText(failure)
        click(R.string.dobavit_vruchnuyu)
        composeRule.runOnIdle { assertEquals("4006381333931", code) }
    }

    @Test
    fun categoryFilterExcludesOtherProducts() {
        val other =
            StockEntry(
                Product("other", "Тестовые яблоки", "local:fruit"),
                entry.batch.copy(id = "other-batch", productId = "other"),
            )
        render {
            ProductsScreen(
                stockToUiState(listOf(entry, other), LocalDate.now()),
                false,
                true,
                {},
                {},
                {},
                {},
                {},
                {},
                {},
                selectedCategoryId = "local:dairy",
            )
        }
        visibleText(entry.product.name)
        composeRule.onNodeWithText(other.product.name).assertDoesNotExist()
    }

    @Test
    fun scannedProductKeepsBarcodeWhenSaved() {
        var savedCode = ""
        var savedName = ""
        render {
            AddProductScreen(
                false,
                {},
                {},
                {},
                {},
                { name, _, _, _, _, code, _, _, _ ->
                    savedName = name
                    savedCode = code
                },
                false,
                emptyMap(),
                {},
                initialGtin = "4006381333931",
                initialName = entry.product.name,
            )
        }
        click(R.string.save_product)
        composeRule.runOnIdle {
            assertEquals(entry.product.name, savedName)
            assertEquals("4006381333931", savedCode)
        }
    }

    @Test
    fun securityDisablesRecoveryForGuest() {
        render { SecurityScreen(null, false, {}, {}, {}, {}, false, {}) }
        visible(R.string.otpravit_pismo).assertIsNotEnabled()
    }

    @Test
    fun mealPlanShowsUnavailableRecipe() {
        val selection = MealPlanSelection("missing", 2)
        render { MealPlanScreen(listOf(PlannedRecipe(selection, null)), false, {}, {}, {}, {}, {}, {}, {}, {}) }
        visible(R.string.retsept_nedostupen_oflayn)
    }

    @Test
    fun productsUsesInjectedRepository() {
        stock.entries.value = listOf(entry)
        render {
            val vm: ProductsViewModel = hiltViewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()
            ProductsScreen(state, false, true, {}, {}, {}, vm::retry, {}, {}, {})
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText(entry.product.name).fetchSemanticsNodes().isNotEmpty()
        }
        visibleText(entry.product.name)
    }

    @Test
    fun productsRetriesInjectedRepositoryFailure() {
        stock.fail = true
        render {
            val vm: ProductsViewModel = hiltViewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()
            ProductsScreen(state, false, true, {}, {}, {}, vm::retry, {}, {}, {})
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText(text(R.string.retry)).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.runOnIdle { stock.fail = false }
        click(R.string.retry)
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText(text(R.string.add_product)).fetchSemanticsNodes().isNotEmpty()
        }
        visible(R.string.add_product)
    }

    @Test
    fun cameraPermissionDenialOffersManualInput() {
        var requested = false
        val owner =
            object : ActivityResultRegistryOwner {
                override val activityResultRegistry =
                    object : ActivityResultRegistry() {
                        override fun <I, O> onLaunch(
                            requestCode: Int,
                            contract: ActivityResultContract<I, O>,
                            input: I,
                            options: ActivityOptionsCompat?,
                        ) {
                            requested = true
                            dispatchResult(requestCode, false)
                        }
                    }
            }
        assertFalse(
            ContextCompat.checkSelfPermission(composeRule.activity, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
        render {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) {
                BarcodeScannerScreen(false, {}, {}, {}, {})
            }
        }
        click(R.string.skanirovat_kameroy)
        if (composeRule.onAllNodesWithText(text(R.string.razreshit_kameru)).fetchSemanticsNodes().isNotEmpty()) {
            click(R.string.razreshit_kameru)
        }
        visible(R.string.dostup_k_kamere_zapreschyon)
        visible(R.string.manual_input)
        composeRule.runOnIdle { assertTrue(requested) }
        click(R.string.manual_input)
        visible(R.string.proverit_shtrikhkod)
    }
}
