package com.example.freshcook.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import app.cash.turbine.test
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AppThemeMode
import com.example.freshcook.domain.model.AuthUser
import com.example.freshcook.domain.model.EmailAuthPurpose
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.model.UserSettings
import com.example.freshcook.domain.model.VerifiedEmailCode
import com.example.freshcook.domain.usecase.ChangePasswordFromEmailUseCase
import com.example.freshcook.domain.usecase.CreateProductWithStockUseCase
import com.example.freshcook.domain.usecase.DeletePersonalRecipeUseCase
import com.example.freshcook.domain.usecase.EditProductStockUseCase
import com.example.freshcook.domain.usecase.GenerateShoppingListUseCase
import com.example.freshcook.domain.usecase.GetPlannedPortionsUseCase
import com.example.freshcook.domain.usecase.GetRecipeDetailsUseCase
import com.example.freshcook.domain.usecase.GetSavedRecipesUseCase
import com.example.freshcook.domain.usecase.LookupProductWithSessionUseCase
import com.example.freshcook.domain.usecase.ManageManualShoppingItemUseCase
import com.example.freshcook.domain.usecase.ManualShoppingAction
import com.example.freshcook.domain.usecase.ObserveCurrentUserUseCase
import com.example.freshcook.domain.usecase.ObserveMealPlanUseCase
import com.example.freshcook.domain.usecase.ObserveShoppingItemsUseCase
import com.example.freshcook.domain.usecase.ObserveStockEntriesUseCase
import com.example.freshcook.domain.usecase.ObserveUserSettingsUseCase
import com.example.freshcook.domain.usecase.RegisterUseCase
import com.example.freshcook.domain.usecase.ResetPasswordUseCase
import com.example.freshcook.domain.usecase.RestoreSessionUseCase
import com.example.freshcook.domain.usecase.SelectRecipeUseCase
import com.example.freshcook.domain.usecase.SetExpiryNotificationsUseCase
import com.example.freshcook.domain.usecase.SetShoppingItemCheckedUseCase
import com.example.freshcook.domain.usecase.SetThemeModeUseCase
import com.example.freshcook.domain.usecase.SignInUseCase
import com.example.freshcook.domain.usecase.VerifyEmailCodeUseCase
import com.example.freshcook.presentation.account.AccountEvent
import com.example.freshcook.presentation.account.AccountViewModel
import com.example.freshcook.presentation.account.EmailCodeStage
import com.example.freshcook.presentation.account.EmailCodeViewModel
import com.example.freshcook.presentation.account.SyncOverviewViewModel
import com.example.freshcook.presentation.calendar.CalendarViewModel
import com.example.freshcook.presentation.calendar.MealPlanViewModel
import com.example.freshcook.presentation.navigation.BarcodeResultRoute
import com.example.freshcook.presentation.navigation.EditProductRoute
import com.example.freshcook.presentation.navigation.ProductDetailsRoute
import com.example.freshcook.presentation.navigation.RecipeDetailsRoute
import com.example.freshcook.presentation.products.AddProductViewModel
import com.example.freshcook.presentation.products.EditProductViewModel
import com.example.freshcook.presentation.products.ProductDetailsUiState
import com.example.freshcook.presentation.products.ProductDetailsViewModel
import com.example.freshcook.presentation.recipes.PersonalRecipesViewModel
import com.example.freshcook.presentation.recipes.RecipeDetailsUiState
import com.example.freshcook.presentation.recipes.RecipeDetailsViewModel
import com.example.freshcook.presentation.scanner.BarcodeLookupState
import com.example.freshcook.presentation.scanner.BarcodeResultViewModel
import com.example.freshcook.presentation.shopping.ShoppingViewModel
import com.example.freshcook.presentation.theme.ThemeViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

/** Exercises the remaining screen state holders with isolated domain collaborators. */
@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelScenariosTest {
    private val store = ViewModelStore()
    private val dispatcher = StandardTestDispatcher()
    private val recipe = Recipe("personal:1", "Soup", 2, emptyList(), emptyList())
    private val stockEntry =
        StockEntry(
            Product("milk", "Milk"),
            StockBatch("batch", "milk", BigDecimal.ONE, MeasurementUnit.LITER, null, "fridge"),
        )
    private val offline = DomainResult.Failure(DomainError.Offline)

    /** Installs a deterministic main dispatcher before each test. */
    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    /** Cancels all ViewModel jobs before restoring the main dispatcher. */
    @After
    fun tearDown() {
        store.clear()
        Dispatchers.resetMain()
    }

    private fun <T : ViewModel> track(viewModel: T): T {
        store.put("subject", viewModel)
        return viewModel
    }

    /** Shopping stops loading and exposes a local repository read failure. */
    @Test
    fun shoppingReadFailureIsDisplayed() =
        runTest {
            val observe = mockk<ObserveShoppingItemsUseCase>()
            every { observe() } returns flow { error("disk unavailable") }
            val vm = track(ShoppingViewModel(observe, mockk(), mockk(), mockk()))
            runCurrent()
            assertFalse(vm.uiState.value.loading)
            assertNotNull(vm.uiState.value.error)
        }

    /** Theme changes are delegated and the persisted preferences are observed. */
    @Test
    fun themeObservesSettingsAndSavesDarkMode() =
        runTest {
            val observe = mockk<ObserveUserSettingsUseCase>()
            val setTheme = mockk<SetThemeModeUseCase>()
            val settings = UserSettings(AppThemeMode.LIGHT, false)
            every { observe() } returns flowOf(settings)
            coEvery { setTheme(AppThemeMode.DARK) } returns DomainResult.Success(Unit)
            val vm = track(ThemeViewModel(observe, setTheme, mockk()))
            vm.settings.test {
                assertEquals(UserSettings(), awaitItem())
                assertEquals(settings, awaitItem())
                vm.setDarkTheme(true)
                runCurrent()
                coVerify(exactly = 1) { setTheme(AppThemeMode.DARK) }
                cancelAndIgnoreRemainingEvents()
            }
        }

    /** Barcode lookup exposes a failure and can recover by retrying. */
    @Test
    fun barcodeRetryRecoversFromOffline() =
        runTest {
            val lookup = mockk<LookupProductWithSessionUseCase>()
            val product = stockEntry.product
            coEvery { lookup("4601234567893") } returns offline andThen DomainResult.Success(product)
            val vm = track(BarcodeResultViewModel(BarcodeResultRoute("4601234567893"), lookup, mockk()))
            runCurrent()
            assertTrue(vm.state.value is BarcodeLookupState.Unavailable)
            vm.retry()
            runCurrent()
            assertEquals(BarcodeLookupState.Found(product), vm.state.value)
        }

    /** Session restoration failure is visible and a retry clears it. */
    @Test
    fun accountSessionRestorationCanRetry() =
        runTest {
            val observe = mockk<ObserveCurrentUserUseCase>()
            every { observe() } returns MutableStateFlow<AuthUser?>(null)
            val restore = mockk<RestoreSessionUseCase>()
            coEvery { restore() } returns offline andThen DomainResult.Success(Unit)
            val vm =
                track(
                    AccountViewModel(observe, restore, mockk(), mockk(), mockk(), mockk(), mockk(), mockk(), mockk(), mockk()),
                )
            runCurrent()
            assertNotNull(vm.sessionError.value)
            vm.restoreSession()
            runCurrent()
            assertNull(vm.sessionError.value)
        }

    /** Overview reads the actual count of locally available recipes. */
    @Test
    fun syncOverviewCountsSavedRecipes() =
        runTest {
            val observe = mockk<ObserveStockEntriesUseCase>()
            val saved = mockk<GetSavedRecipesUseCase>()
            every { observe() } returns flowOf(listOf(stockEntry))
            coEvery { saved() } returns DomainResult.Success(listOf(recipe))
            val vm = track(SyncOverviewViewModel(observe, saved))
            runCurrent()
            assertEquals(1, vm.recipeCount.value)
            vm.stocks.test {
                assertEquals(0, awaitItem())
                assertEquals(1, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    /** OTP verification exposes a retry after offline failure and confirms on success. */
    @Test
    fun emailVerificationRetriesAndConfirms() =
        runTest {
            val verify = mockk<VerifyEmailCodeUseCase>()
            val email = "user@example.org"
            val verified = VerifiedEmailCode(EmailAuthPurpose.CONFIRMATION, email, "test-token")
            coEvery { verify(email, "123456", EmailAuthPurpose.CONFIRMATION) } returns offline andThen DomainResult.Success(verified)
            val vm = track(EmailCodeViewModel(verify, mockk(), mockk(), mockk()))
            vm.initialize(email, false)
            vm.verify("123456")
            runCurrent()
            assertTrue(vm.state.value.retry)
            assertFalse(vm.state.value.busy)
            vm.verify("123456")
            runCurrent()
            assertEquals(EmailCodeStage.CONFIRMED, vm.state.value.stage)
            assertFalse(vm.state.value.busy)
        }

    /** Calendar receives stock changes from its domain observer. */
    @Test
    fun calendarObservesStockUpdates() =
        runTest {
            val source = MutableStateFlow<List<StockEntry>>(emptyList())
            val observe = mockk<ObserveStockEntriesUseCase>()
            every { observe() } returns source
            val vm = track(CalendarViewModel(observe))
            vm.entries.test {
                assertEquals(emptyList<StockEntry>(), awaitItem())
                source.value = listOf(stockEntry)
                assertEquals(listOf(stockEntry), awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    /** Meal plan combines a selection and its loaded recipe. */
    @Test
    fun mealPlanLoadsSelectedRecipe() =
        runTest {
            val observe = mockk<ObserveMealPlanUseCase>()
            val details = mockk<GetRecipeDetailsUseCase>()
            val selection = MealPlanSelection(recipe.id, 3)
            every { observe() } returns flowOf(listOf(selection))
            coEvery { details(recipe.id) } returns DomainResult.Success(recipe)
            val vm = track(MealPlanViewModel(observe, details, mockk(), mockk()))
            vm.items.test {
                assertTrue(awaitItem().isEmpty())
                val item = awaitItem().single()
                assertEquals(selection, item.selection)
                assertEquals(recipe, item.recipe)
                cancelAndIgnoreRemainingEvents()
            }
        }

    /** Recipe details reload after a failure and constrain the portions to a valid range. */
    @Test
    fun recipeDetailsRetryAndPortionLimits() =
        runTest {
            val details = mockk<GetRecipeDetailsUseCase>()
            val planned = mockk<GetPlannedPortionsUseCase>()
            coEvery { details(recipe.id) } returns offline andThen DomainResult.Success(recipe)
            coEvery { planned(recipe.id) } returns 3
            val vm =
                track(
                    RecipeDetailsViewModel(
                        RecipeDetailsRoute(recipe.id),
                        details,
                        planned,
                        mockk(),
                        mockk(),
                        mockk(),
                    ),
                )
            runCurrent()
            assertTrue(vm.uiState.value is RecipeDetailsUiState.Error)
            vm.reload()
            runCurrent()
            assertEquals(3, (vm.uiState.value as RecipeDetailsUiState.Content).portions)
            vm.changePortions(100)
            assertEquals(99, (vm.uiState.value as RecipeDetailsUiState.Content).portions)
            vm.changePortions(0)
            assertEquals(1, (vm.uiState.value as RecipeDetailsUiState.Content).portions)
        }

    /** Personal recipes exclude remote cached entries and are sorted by title. */
    @Test
    fun personalRecipesAreFilteredAndSorted() =
        runTest {
            val saved = mockk<GetSavedRecipesUseCase>()
            val first = recipe.copy(id = "personal:2", title = "Apple")
            val cached = recipe.copy(id = "remote:3")
            coEvery { saved() } returns DomainResult.Success(listOf(recipe, cached, first))
            val vm = track(PersonalRecipesViewModel(saved, mockk()))
            runCurrent()
            assertEquals(listOf(first, recipe), vm.recipes.value)
            assertFalse(vm.loading.value)
            assertNull(vm.error.value)
        }

    /** Product details resolve the selected batch and update when it disappears. */
    @Test
    fun productDetailsReactToBatchRemoval() =
        runTest {
            val source = MutableStateFlow(listOf(stockEntry))
            val observe = mockk<ObserveStockEntriesUseCase>()
            every { observe() } returns source
            val vm = track(ProductDetailsViewModel(ProductDetailsRoute("batch"), observe, mockk()))
            vm.uiState.test {
                assertEquals(ProductDetailsUiState.Loading, awaitItem())
                assertEquals(ProductDetailsUiState.Content(stockEntry), awaitItem())
                source.value = emptyList()
                assertEquals(ProductDetailsUiState.NotFound, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    /** Edit form maps domain validation errors to the matching field. */
    @Test
    fun editProductDisplaysValidationError() =
        runTest {
            val observe = mockk<ObserveStockEntriesUseCase>()
            val edit = mockk<EditProductStockUseCase>()
            every { observe() } returns flowOf(listOf(stockEntry))
            val failure = DomainResult.Failure(DomainError.InvalidInput("name", "Required"))
            coEvery { edit(stockEntry, "", "1", MeasurementUnit.LITER, "fridge", "", true, null, "", null) } returns failure
            val vm = track(EditProductViewModel(EditProductRoute("batch"), observe, edit))
            vm.entry.test {
                assertNull(awaitItem())
                assertEquals(stockEntry, awaitItem())
                vm.save("", "1", MeasurementUnit.LITER, "fridge", "", true, null, "", null)
                runCurrent()
                assertEquals(mapOf("name" to "Required"), vm.errors.value)
                assertFalse(vm.saving.value)
                cancelAndIgnoreRemainingEvents()
            }
        }

    /** Add form exposes validation errors and emits a saved event on successful retry. */
    @Test
    fun addProductValidationAndRetry() =
        runTest {
            val create = mockk<CreateProductWithStockUseCase>()
            val failure = DomainResult.Failure(DomainError.InvalidInput("name", "Required"))
            coEvery { create("", "1", MeasurementUnit.LITER, "fridge", "", "", true, null, null) } returns failure
            coEvery { create("Milk", "1", MeasurementUnit.LITER, "fridge", "", "", true, null, null) } returns
                DomainResult.Success(Unit)
            val vm = track(AddProductViewModel(create))
            vm.save("", "1", MeasurementUnit.LITER, "fridge", "", "", true, null, null)
            runCurrent()
            assertEquals(mapOf("name" to "Required"), vm.errors.value)
            vm.saved.test {
                vm.save("Milk", "1", MeasurementUnit.LITER, "fridge", "", "", true, null, null)
                assertEquals(Unit, awaitItem())
                runCurrent()
                assertTrue(vm.errors.value.isEmpty())
                assertFalse(vm.saving.value)
                cancelAndIgnoreRemainingEvents()
            }
        }

    /** Login retains a retryable failure and successful registration emits confirmation navigation. */
    @Test
    fun accountLoginAndRegistrationEvents() =
        runTest {
            val observe = mockk<ObserveCurrentUserUseCase>()
            val restore = mockk<RestoreSessionUseCase>()
            val signIn = mockk<SignInUseCase>()
            val register = mockk<RegisterUseCase>()
            val reset = mockk<ResetPasswordUseCase>()
            val email = "user@example.org"
            val password = "password123"
            val user = AuthUser("id", email, "User")
            every { observe() } returns MutableStateFlow<AuthUser?>(null)
            coEvery { restore() } returns DomainResult.Success(Unit)
            coEvery { signIn(email, password) } returns offline andThen DomainResult.Success(user)
            coEvery { register("User", email, password) } returns DomainResult.Success(null)
            coEvery { reset(email) } returns DomainResult.Success(Unit)
            val vm =
                track(AccountViewModel(observe, restore, mockk(), mockk(), signIn, register, reset, mockk(), mockk(), mockk()))
            runCurrent()
            vm.login(email, password)
            runCurrent()
            assertEquals(AccountEvent.SIGNED_IN, vm.actionFailure.value?.action)
            assertFalse(vm.busy.value)
            vm.events.test {
                vm.login(email, password)
                assertEquals(AccountEvent.SIGNED_IN, awaitItem())
                runCurrent()
                assertNull(vm.actionFailure.value)
                vm.register("User", email, password)
                assertEquals(AccountEvent.NEEDS_CONFIRMATION, awaitItem())
                runCurrent()
                assertEquals(email, vm.confirmationEmail.value)
                vm.recover(email)
                assertEquals(AccountEvent.RECOVERY_SENT, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    /** Verified recovery permits a password change and displays invalid-password feedback first. */
    @Test
    fun recoveryPasswordCanBeCorrected() =
        runTest {
            val verify = mockk<VerifyEmailCodeUseCase>()
            val change = mockk<ChangePasswordFromEmailUseCase>()
            val email = "user@example.org"
            val grant = VerifiedEmailCode(EmailAuthPurpose.RECOVERY, email, "test-token")
            coEvery { verify(email, "123456", EmailAuthPurpose.RECOVERY) } returns DomainResult.Success(grant)
            coEvery { change(grant, "short", "short") } returns DomainResult.Failure(DomainError.InvalidInput("password", "Too short"))
            coEvery { change(grant, "password123", "password123") } returns DomainResult.Success(Unit)
            val vm = track(EmailCodeViewModel(verify, change, mockk(), mockk()))
            vm.initialize(email, true)
            vm.verify("123456")
            runCurrent()
            assertEquals(EmailCodeStage.RECOVERY, vm.state.value.stage)
            vm.savePassword("short", "short")
            runCurrent()
            assertEquals(mapOf("password" to "Too short"), vm.state.value.fieldErrors)
            vm.savePassword("password123", "password123")
            runCurrent()
            assertEquals(EmailCodeStage.PASSWORD_CHANGED, vm.state.value.stage)
            assertFalse(vm.state.value.busy)
        }

    /** Shopping mutations validate quantities, release busy state and report failures. */
    @Test
    fun shoppingMutationsReleaseBusyState() =
        runTest {
            val observe = mockk<ObserveShoppingItemsUseCase>()
            val manage = mockk<ManageManualShoppingItemUseCase>()
            val generate = mockk<GenerateShoppingListUseCase>()
            val checked = mockk<SetShoppingItemCheckedUseCase>()
            every { observe() } returns flowOf(emptyList())
            coEvery { manage(any()) } returns DomainResult.Success(Unit)
            coEvery { generate() } returns offline
            coEvery { checked("item", true) } returns offline
            val vm = track(ShoppingViewModel(observe, manage, generate, checked))
            runCurrent()
            vm.addManual("Milk", "0", MeasurementUnit.LITER)
            coVerify(exactly = 0) { manage(any()) }
            vm.addManual(" Milk ", "1,5", MeasurementUnit.LITER)
            runCurrent()
            coVerify(exactly = 1) {
                manage(match { it is ManualShoppingAction.Save && it.name == "Milk" && it.quantity == BigDecimal("1.5") })
            }
            assertFalse(vm.uiState.value.busy)
            vm.setChecked("item", true)
            runCurrent()
            assertTrue(
                vm.uiState.value.pendingChecks
                    .isEmpty(),
            )
            vm.messages.test {
                vm.refreshGenerated()
                assertTrue(awaitItem().isNotBlank())
                assertFalse(vm.uiState.value.busy)
                cancelAndIgnoreRemainingEvents()
            }
        }

    /** A recipe remains in the plan even when regenerating shopping items fails. */
    @Test
    fun recipePlanPersistsWhenShoppingRefreshFails() =
        runTest {
            val details = mockk<GetRecipeDetailsUseCase>()
            val planned = mockk<GetPlannedPortionsUseCase>()
            val select = mockk<SelectRecipeUseCase>()
            val generate = mockk<GenerateShoppingListUseCase>()
            val delete = mockk<DeletePersonalRecipeUseCase>()
            coEvery { details(recipe.id) } returns DomainResult.Success(recipe)
            coEvery { planned(recipe.id) } returns null
            coEvery { select(recipe.id, 4) } returns DomainResult.Success(Unit)
            coEvery { generate() } returns offline
            coEvery { delete(recipe.id) } returns DomainResult.Success(Unit)
            val vm = track(RecipeDetailsViewModel(RecipeDetailsRoute(recipe.id), details, planned, select, generate, delete))
            runCurrent()
            vm.changePortions(4)
            vm.addToPlan()
            runCurrent()
            val state = vm.uiState.value as RecipeDetailsUiState.Content
            assertEquals(4, state.savedPortions)
            assertFalse(state.saving)
            vm.removed.test {
                vm.deletePersonalRecipe()
                assertEquals(Unit, awaitItem())
                runCurrent()
                assertFalse(vm.deleting.value)
                cancelAndIgnoreRemainingEvents()
            }
        }

    /** Settings errors are surfaced without changing the displayed persisted preference. */
    @Test
    fun themeNotificationFailureIsReported() =
        runTest {
            val observe = mockk<ObserveUserSettingsUseCase>()
            val notifications = mockk<SetExpiryNotificationsUseCase>()
            every { observe() } returns flowOf(UserSettings())
            coEvery { notifications(false) } returns offline
            val vm = track(ThemeViewModel(observe, mockk(), notifications))
            vm.errors.test {
                vm.setExpiryNotifications(false)
                assertTrue(awaitItem().isNotBlank())
                assertTrue(vm.settings.value.expiryNotificationsEnabled)
                cancelAndIgnoreRemainingEvents()
            }
        }
}
