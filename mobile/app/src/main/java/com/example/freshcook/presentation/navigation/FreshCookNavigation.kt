package com.example.freshcook.presentation.navigation

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.freshcook.R
import com.example.freshcook.domain.model.AppThemeMode
import com.example.freshcook.presentation.account.AccountEvent
import com.example.freshcook.presentation.account.AccountViewModel
import com.example.freshcook.presentation.account.EditProfileScreen
import com.example.freshcook.presentation.account.EmailCodeScreen
import com.example.freshcook.presentation.account.EmailCodeViewModel
import com.example.freshcook.presentation.account.LoginScreen
import com.example.freshcook.presentation.account.ProfileScreen
import com.example.freshcook.presentation.account.RecoverScreen
import com.example.freshcook.presentation.account.RegisterScreen
import com.example.freshcook.presentation.account.SecurityScreen
import com.example.freshcook.presentation.account.SettingsScreen
import com.example.freshcook.presentation.account.SyncOverviewScreen
import com.example.freshcook.presentation.account.SyncOverviewViewModel
import com.example.freshcook.presentation.calendar.CalendarScreen
import com.example.freshcook.presentation.calendar.CalendarViewModel
import com.example.freshcook.presentation.calendar.MealPlanScreen
import com.example.freshcook.presentation.calendar.MealPlanViewModel
import com.example.freshcook.presentation.products.AddProductScreen
import com.example.freshcook.presentation.products.AddProductViewModel
import com.example.freshcook.presentation.products.EditProductScreen
import com.example.freshcook.presentation.products.EditProductViewModel
import com.example.freshcook.presentation.products.ProductCategoriesScreen
import com.example.freshcook.presentation.products.ProductDetailsScreen
import com.example.freshcook.presentation.products.ProductDetailsViewModel
import com.example.freshcook.presentation.products.ProductsScreen
import com.example.freshcook.presentation.products.ProductsViewModel
import com.example.freshcook.presentation.recipes.AddPersonalRecipeScreen
import com.example.freshcook.presentation.recipes.MyRecipesScreen
import com.example.freshcook.presentation.recipes.PersonalRecipesViewModel
import com.example.freshcook.presentation.recipes.RecipeDetailsScreen
import com.example.freshcook.presentation.recipes.RecipeDetailsViewModel
import com.example.freshcook.presentation.recipes.RecipesScreen
import com.example.freshcook.presentation.recipes.RecipesViewModel
import com.example.freshcook.presentation.scanner.BarcodeResultScreen
import com.example.freshcook.presentation.scanner.BarcodeResultViewModel
import com.example.freshcook.presentation.scanner.BarcodeScannerScreen
import com.example.freshcook.presentation.shopping.ShoppingScreen
import com.example.freshcook.presentation.shopping.ShoppingViewModel
import com.example.freshcook.presentation.theme.ThemeViewModel
import com.example.freshcook.presentation.ui.components.FreshCookTab
import com.example.freshcook.presentation.ui.theme.FreshCookTheme
import kotlinx.coroutines.flow.collectLatest

/** Hosts application navigation and connects account and theme state to the UI. */
@Composable
fun FreshCookApp(
    themeViewModel: ThemeViewModel = hiltViewModel(),
    accountViewModel: AccountViewModel = hiltViewModel(),
) {
    val texts = LocalResources.current
    val controller = rememberNavController()
    val settings by themeViewModel.settings.collectAsStateWithLifecycle()
    val user by accountViewModel.user.collectAsStateWithLifecycle()
    val accountBusy by accountViewModel.busy.collectAsStateWithLifecycle()
    val avatar by accountViewModel.avatar.collectAsStateWithLifecycle()
    val activeAvatar = avatar?.takeIf { it.userId == user?.id }
    val accountErrors by accountViewModel.fieldErrors.collectAsStateWithLifecycle()
    val actionFailure by accountViewModel.actionFailure.collectAsStateWithLifecycle()
    val sessionError by accountViewModel.sessionError.collectAsStateWithLifecycle()
    val darkTheme =
        when (settings.themeMode) {
            AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            AppThemeMode.LIGHT -> false
            AppThemeMode.DARK -> true
        }
    val activity = LocalActivity.current
    SideEffect {
        activity?.window?.let { window ->
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
        }
    }
    val snackbarState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackbarHost: @Composable () -> Unit = {
        SnackbarHost(snackbarState) { data ->
            Snackbar(
                data,
                shape = RoundedCornerShape(12.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                actionColor = MaterialTheme.colorScheme.primary,
            )
        }
    }
    val navigateTab: (FreshCookTab) -> Unit = { tab ->
        val route: Any =
            when (tab) {
                FreshCookTab.PRODUCTS -> ProductsRoute
                FreshCookTab.RECIPES -> RecipesRoute
                FreshCookTab.SHOPPING -> ShoppingRoute
                FreshCookTab.CALENDAR -> CalendarRoute
            }
        controller.navigate(route) {
            // Нельзя сохранять стек вкладок как один стек стартового экрана:
            // после входа это восстанавливало Login/Shopping вместо выбранной вкладки.
            popUpTo<ProductsRoute> { inclusive = false }
            launchSingleTop = true
            restoreState = false
        }
    }
    val goProfile = { controller.navigate(ProfileRoute) }
    val goAddProduct = { controller.navigate(AddProductRoute) }
    val back = {
        controller.popBackStack()
        Unit
    }

    LifecycleEventEffect(Lifecycle.Event.ON_START) { accountViewModel.restoreSession() }

    LaunchedEffect(themeViewModel) {
        themeViewModel.errors.collect { snackbarState.showSnackbar(it, duration = SnackbarDuration.Short) }
    }
    LaunchedEffect(accountViewModel) {
        accountViewModel.messages.collect { snackbarState.showSnackbar(it, duration = SnackbarDuration.Short) }
    }
    LaunchedEffect(accountViewModel) {
        accountViewModel.actionFailureEvents.collectLatest {
            snackbarState.showSnackbar(it, duration = SnackbarDuration.Long)
        }
    }
    LaunchedEffect(sessionError) {
        val message = sessionError ?: return@LaunchedEffect
        val result = snackbarState.showSnackbar(message, actionLabel = texts.getString(R.string.retry), duration = SnackbarDuration.Long)
        if (result == SnackbarResult.ActionPerformed) accountViewModel.restoreSession()
    }
    LaunchedEffect(accountViewModel) {
        accountViewModel.events.collect { event ->
            when (event) {
                AccountEvent.SIGNED_IN -> {
                    controller.navigate(ProfileRoute) {
                        popUpTo<ProductsRoute> { inclusive = false }
                        launchSingleTop = true
                    }
                    snackbarState.showSnackbar(texts.getString(R.string.vkhod_vypolnen), duration = SnackbarDuration.Short)
                }

                AccountEvent.NEEDS_CONFIRMATION -> {
                    controller.navigate(CheckEmailRoute(email = accountViewModel.confirmationEmail.value))
                }

                AccountEvent.RECOVERY_SENT -> {
                    controller.navigate(CheckEmailRoute(recovery = true, email = accountViewModel.confirmationEmail.value))
                }

                AccountEvent.PROFILE_UPDATED -> {
                    controller.popBackStack()
                    snackbarState.showSnackbar(texts.getString(R.string.imya_sokhraneno), duration = SnackbarDuration.Short)
                }

                AccountEvent.SIGNED_OUT -> {
                    snackbarState.showSnackbar(texts.getString(R.string.vy_vyshli_iz_akkaunta), duration = SnackbarDuration.Short)
                }

                AccountEvent.ACCOUNT_DELETED -> {
                    controller.navigate(ProductsRoute) { popUpTo<ProductsRoute> { inclusive = false } }
                    snackbarState.showSnackbar(texts.getString(R.string.akkaunt_udalyon_lokalnye_dannye))
                }
            }
        }
    }
    LaunchedEffect(controller) {
        controller.currentBackStackEntryFlow.collect { snackbarState.currentSnackbarData?.dismiss() }
    }
    FreshCookTheme(darkTheme = darkTheme) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            NavHost(controller, startDestination = ProductsRoute, modifier = Modifier.fillMaxSize()) {
                composable<ProductsRoute> {
                    val vm: ProductsViewModel = hiltViewModel()
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    ProductsScreen(
                        state,
                        darkTheme,
                        false,
                        themeViewModel::setDarkTheme,
                        { controller.navigate(AllProductsRoute) },
                        {},
                        vm::retry,
                        goAddProduct,
                        { id -> controller.navigate(ProductDetailsRoute(id)) },
                        goProfile,
                        onTabSelected = navigateTab,
                        snackbarHost = snackbarHost,
                    )
                }
                composable<AllProductsRoute> {
                    val vm: ProductsViewModel = hiltViewModel()
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    ProductsScreen(
                        state,
                        darkTheme,
                        true,
                        themeViewModel::setDarkTheme,
                        {},
                        back,
                        vm::retry,
                        goAddProduct,
                        { id -> controller.navigate(ProductDetailsRoute(id)) },
                        goProfile,
                        onTabSelected = navigateTab,
                        snackbarHost = snackbarHost,
                        onShowCategories = { controller.navigate(ProductCategoriesRoute) },
                        onCategoryClick = { controller.navigate(ProductCategoryRoute(it)) },
                    )
                }
                composable<ProductDetailsRoute> { entry ->
                    val id = entry.toRoute<ProductDetailsRoute>().batchId
                    val vm: ProductDetailsViewModel = hiltViewModel()
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    val deleting by vm.deleting.collectAsStateWithLifecycle()
                    LaunchedEffect(vm) {
                        vm.messages.collect { snackbarState.showSnackbar(it, duration = SnackbarDuration.Short) }
                    }
                    LaunchedEffect(vm) {
                        vm.deleted.collect {
                            controller.popBackStack()
                            snackbarState.showSnackbar(texts.getString(R.string.produkt_udalyon), duration = SnackbarDuration.Short)
                        }
                    }
                    ProductDetailsScreen(
                        state,
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        goProfile,
                        navigateTab,
                        snackbarHost,
                        onEdit = { controller.navigate(EditProductRoute(id)) },
                        onDelete = vm::delete,
                        deleting = deleting,
                    )
                }
                composable<EditProductRoute> {
                    val vm: EditProductViewModel = hiltViewModel()
                    val entry by vm.entry.collectAsStateWithLifecycle()
                    val saving by vm.saving.collectAsStateWithLifecycle()
                    val errors by vm.errors.collectAsStateWithLifecycle()
                    LaunchedEffect(vm) {
                        vm.messages.collect { snackbarState.showSnackbar(it, duration = SnackbarDuration.Short) }
                    }
                    LaunchedEffect(vm) {
                        vm.saved.collect {
                            controller.popBackStack()
                            snackbarState.showSnackbar(texts.getString(R.string.izmeneniya_sokhraneny), duration = SnackbarDuration.Short)
                        }
                    }
                    if (entry == null) {
                        com.example.freshcook.presentation.common.FreshCookScreenFrame(
                            texts.getString(R.string.izmenit_produkt),
                            texts.getString(R.string.zagruzka_dannykh),
                            darkTheme,
                            themeViewModel::setDarkTheme,
                            back,
                            snackbarHost = snackbarHost,
                        ) {
                            item {
                                com.example.freshcook.presentation.ui.components.FreshCookStatePanel(
                                    com.example.freshcook.presentation.ui.components.FreshCookScreenState.LOADING,
                                )
                            }
                        }
                    } else {
                        EditProductScreen(
                            requireNotNull(entry),
                            darkTheme,
                            themeViewModel::setDarkTheme,
                            back,
                            vm::save,
                            saving,
                            errors,
                            snackbarHost,
                        )
                    }
                }
                composable<AddProductRoute> { entry ->
                    val scannedGtin by entry.savedStateHandle.getStateFlow("scannedGtin", "").collectAsStateWithLifecycle()
                    val scannedName by entry.savedStateHandle.getStateFlow("scannedName", "").collectAsStateWithLifecycle()
                    val scannedImage by entry.savedStateHandle.getStateFlow<String?>("scannedImage", null).collectAsStateWithLifecycle()
                    val vm: AddProductViewModel = hiltViewModel()
                    val saving by vm.saving.collectAsStateWithLifecycle()
                    val errors by vm.errors.collectAsStateWithLifecycle()
                    LaunchedEffect(vm) {
                        vm.messages.collect { snackbarState.showSnackbar(it, duration = SnackbarDuration.Short) }
                    }
                    LaunchedEffect(vm) {
                        vm.saved.collect {
                            controller.popBackStack()
                            snackbarState.showSnackbar(texts.getString(R.string.produkt_sokhranyon))
                        }
                    }
                    AddProductScreen(
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        goProfile,
                        navigateTab,
                        vm::save,
                        saving,
                        errors,
                        snackbarHost,
                        initialGtin = scannedGtin,
                        initialName = scannedName,
                        catalogImage = scannedImage,
                        onScanClick = { controller.navigate(BarcodeScannerRoute) },
                    )
                }
                composable<RecipesRoute> {
                    val vm: RecipesViewModel = hiltViewModel()
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.reloadSaved() }
                    LaunchedEffect(vm) { vm.messages.collect { snackbarState.showSnackbar(it, duration = SnackbarDuration.Short) } }
                    RecipesScreen(
                        state,
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        goProfile,
                        navigateTab,
                        vm::onQueryChange,
                        vm::search,
                        { id -> controller.navigate(RecipeDetailsRoute(id)) },
                        snackbarHost = snackbarHost,
                        onMyRecipes = { controller.navigate(MyRecipesRoute) },
                        onRetrySaved = vm::reloadSaved,
                    )
                }
                composable<RecipeDetailsRoute> { entry ->
                    val id = entry.toRoute<RecipeDetailsRoute>().recipeId
                    val vm: RecipeDetailsViewModel = hiltViewModel()
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    val deleting by vm.deleting.collectAsStateWithLifecycle()
                    LaunchedEffect(entry, vm) {
                        entry.savedStateHandle.getStateFlow("recipe_edited", false).collect { edited ->
                            if (edited) {
                                entry.savedStateHandle["recipe_edited"] = false
                                vm.reload()
                            }
                        }
                    }
                    LaunchedEffect(vm) { vm.messages.collect { snackbarState.showSnackbar(it, duration = SnackbarDuration.Short) } }
                    LaunchedEffect(vm) {
                        vm.removed.collect {
                            controller.navigate(MyRecipesRoute) {
                                popUpTo<RecipesRoute> { inclusive = false }
                                launchSingleTop = true
                            }
                            snackbarState.showSnackbar(texts.getString(R.string.retsept_udalyon), duration = SnackbarDuration.Short)
                        }
                    }
                    RecipeDetailsScreen(
                        state,
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        goProfile,
                        back,
                        navigateTab,
                        vm::changePortions,
                        vm::addToPlan,
                        vm::reload,
                        snackbarHost = snackbarHost,
                        onEdit = { controller.navigate(EditPersonalRecipeRoute(id)) },
                        onDelete = vm::deletePersonalRecipe,
                        deleting = deleting,
                    )
                }
                composable<ProductCategoriesRoute> {
                    val vm: ProductsViewModel = hiltViewModel()
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    ProductCategoriesScreen(
                        state,
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        { categoryId ->
                            controller.navigate(ProductCategoryRoute(categoryId)) {
                                popUpTo<ProductCategoriesRoute> { inclusive = true }
                            }
                        },
                        snackbarHost,
                    )
                }
                composable<ProductCategoryRoute> { entry ->
                    val categoryId = entry.toRoute<ProductCategoryRoute>().categoryId
                    val vm: ProductsViewModel = hiltViewModel()
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    ProductsScreen(
                        state,
                        darkTheme,
                        true,
                        themeViewModel::setDarkTheme,
                        {},
                        back,
                        vm::retry,
                        goAddProduct,
                        { id -> controller.navigate(ProductDetailsRoute(id)) },
                        goProfile,
                        onTabSelected = navigateTab,
                        snackbarHost = snackbarHost,
                        selectedCategoryId = categoryId,
                        onShowCategories = {
                            controller.navigate(ProductCategoriesRoute) {
                                popUpTo<AllProductsRoute> { inclusive = false }
                            }
                        },
                        onCategoryClick = {},
                    )
                }
                composable<MyRecipesRoute> { entry ->
                    val vm: PersonalRecipesViewModel = hiltViewModel()
                    LaunchedEffect(entry, vm) {
                        entry.savedStateHandle.getStateFlow("my_recipes_changed", false).collect { changed ->
                            if (changed) {
                                entry.savedStateHandle["my_recipes_changed"] = false
                                vm.refresh()
                            }
                        }
                    }
                    val recipes by vm.recipes.collectAsStateWithLifecycle()
                    val loading by vm.loading.collectAsStateWithLifecycle()
                    val error by vm.error.collectAsStateWithLifecycle()
                    MyRecipesScreen(
                        recipes,
                        loading,
                        error,
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        { controller.navigate(RecipeDetailsRoute(it)) },
                        { controller.navigate(AddPersonalRecipeRoute) },
                        vm::refresh,
                        snackbarHost,
                        onTabSelected = navigateTab,
                    )
                }
                composable<AddPersonalRecipeRoute> {
                    val vm: PersonalRecipesViewModel = hiltViewModel()
                    val saving by vm.saving.collectAsStateWithLifecycle()
                    val error by vm.error.collectAsStateWithLifecycle()
                    LaunchedEffect(vm) {
                        vm.saved.collect { recipe ->
                            controller.previousBackStackEntry?.savedStateHandle?.set("my_recipes_changed", true)
                            controller.navigate(RecipeDetailsRoute(recipe.id)) {
                                popUpTo<AddPersonalRecipeRoute> { inclusive = true }
                            }
                            snackbarState.showSnackbar(texts.getString(R.string.retsept_sokhranyon), duration = SnackbarDuration.Short)
                        }
                    }
                    AddPersonalRecipeScreen(
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        vm::save,
                        saving,
                        error,
                        snackbarHost,
                    )
                }
                composable<EditPersonalRecipeRoute> { entry ->
                    val id = entry.toRoute<EditPersonalRecipeRoute>().recipeId
                    val vm: PersonalRecipesViewModel = hiltViewModel()
                    val recipes by vm.recipes.collectAsStateWithLifecycle()
                    val loading by vm.loading.collectAsStateWithLifecycle()
                    val error by vm.error.collectAsStateWithLifecycle()
                    val saving by vm.saving.collectAsStateWithLifecycle()
                    LaunchedEffect(vm) {
                        vm.saved.collect {
                            controller.previousBackStackEntry?.savedStateHandle?.set("recipe_edited", true)
                            val myRecipesEntry = runCatching { controller.getBackStackEntry<MyRecipesRoute>() }.getOrNull()
                            myRecipesEntry?.savedStateHandle?.set("my_recipes_changed", true)
                            controller.popBackStack()
                            snackbarState.showSnackbar(texts.getString(R.string.retsept_izmenyon), duration = SnackbarDuration.Short)
                        }
                    }
                    val recipe = recipes.firstOrNull { it.id == id }
                    if (recipe != null) {
                        AddPersonalRecipeScreen(
                            darkTheme,
                            themeViewModel::setDarkTheme,
                            back,
                            vm::save,
                            saving,
                            error,
                            snackbarHost,
                            initialRecipe = recipe,
                        )
                    } else {
                        com.example.freshcook.presentation.common.FreshCookScreenFrame(
                            texts.getString(R.string.izmenit_retsept),
                            texts.getString(R.string.lokalnye_dannye),
                            darkTheme,
                            themeViewModel::setDarkTheme,
                            back,
                            snackbarHost = snackbarHost,
                        ) {
                            item {
                                com.example.freshcook.presentation.ui.components.FreshCookStatePanel(
                                    if (loading) {
                                        com.example.freshcook.presentation.ui.components.FreshCookScreenState.LOADING
                                    } else {
                                        com.example.freshcook.presentation.ui.components.FreshCookScreenState.EMPTY
                                    },
                                    description =
                                        if (loading) {
                                            texts.getString(R.string.zagruzhaem_retsept)
                                        } else {
                                            texts.getString(R.string.retsept_ne_nayden)
                                        },
                                )
                            }
                        }
                    }
                }
                composable<BarcodeScannerRoute> {
                    BarcodeScannerScreen(
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        { controller.navigate(BarcodeResultRoute(it)) },
                        snackbarHost,
                    )
                }
                composable<BarcodeResultRoute> {
                    val vm: BarcodeResultViewModel = hiltViewModel()
                    val state by vm.state.collectAsStateWithLifecycle()
                    BarcodeResultScreen(
                        vm.code,
                        state,
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        vm::retry,
                        { code, name, image ->
                            val addEntry = runCatching { controller.getBackStackEntry<AddProductRoute>() }.getOrNull()
                            if (addEntry != null) {
                                addEntry.savedStateHandle["scannedGtin"] = code
                                addEntry.savedStateHandle["scannedName"] = name
                                addEntry.savedStateHandle["scannedImage"] = image
                                controller.popBackStack<AddProductRoute>(inclusive = false)
                            } else {
                                controller.navigate(AddScannedProductRoute(code, name))
                            }
                        },
                        snackbarHost,
                    )
                }
                composable<AddScannedProductRoute> { entry ->
                    val args = entry.toRoute<AddScannedProductRoute>()
                    val vm: AddProductViewModel = hiltViewModel()
                    val saving by vm.saving.collectAsStateWithLifecycle()
                    val errors by vm.errors.collectAsStateWithLifecycle()
                    LaunchedEffect(vm) {
                        vm.messages.collect { snackbarState.showSnackbar(it, duration = SnackbarDuration.Short) }
                    }
                    LaunchedEffect(vm) {
                        vm.saved.collect {
                            controller.navigate(ProductsRoute) { popUpTo<ProductsRoute> { inclusive = false } }
                            snackbarState.showSnackbar(texts.getString(R.string.produkt_sokhranyon), duration = SnackbarDuration.Short)
                        }
                    }
                    AddProductScreen(
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        goProfile,
                        navigateTab,
                        vm::save,
                        saving,
                        errors,
                        snackbarHost,
                        initialGtin = args.gtin,
                        initialName = args.productName,
                        onScanClick = { controller.navigate(BarcodeScannerRoute) },
                    )
                }
                composable<ShoppingRoute> {
                    val vm: ShoppingViewModel = hiltViewModel()
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    LaunchedEffect(vm) { vm.messages.collect { snackbarState.showSnackbar(it, duration = SnackbarDuration.Short) } }
                    ShoppingScreen(
                        state,
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        goProfile,
                        navigateTab,
                        vm::addManual,
                        vm::setChecked,
                        vm::delete,
                        vm::refreshGenerated,
                        snackbarHost = snackbarHost,
                    )
                }
                composable<CalendarRoute> {
                    val vm: CalendarViewModel = hiltViewModel()
                    val entries by vm.entries.collectAsStateWithLifecycle()
                    CalendarScreen(
                        entries,
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        goProfile,
                        navigateTab,
                        onPlanClick = { controller.navigate(MealPlanRoute) },
                        snackbarHost = snackbarHost,
                    )
                }
                composable<MealPlanRoute> {
                    val vm: MealPlanViewModel = hiltViewModel()
                    val items by vm.items.collectAsStateWithLifecycle()
                    LaunchedEffect(vm) { vm.messages.collect { snackbarState.showSnackbar(it, duration = SnackbarDuration.Short) } }
                    MealPlanScreen(
                        items,
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        goProfile,
                        navigateTab,
                        { id -> controller.navigate(RecipeDetailsRoute(id)) },
                        vm::removeRecipe,
                        { controller.navigate(ShoppingRoute) },
                        snackbarHost,
                    )
                }
                composable<ProfileRoute> {
                    ProfileScreen(
                        user,
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        {
                            accountViewModel.clearErrors()
                            controller.navigate(LoginRoute)
                        },
                        {
                            accountViewModel.clearErrors()
                            controller.navigate(EditProfileRoute)
                        },
                        { controller.navigate(SettingsRoute) },
                        {
                            accountViewModel.clearErrors()
                            controller.navigate(SecurityRoute)
                        },
                        { controller.navigate(SyncOverviewRoute) },
                        accountViewModel::logout,
                        accountBusy,
                        snackbarHost,
                        avatarUri = activeAvatar?.imageUri,
                        sessionError = sessionError,
                        onRetrySession = accountViewModel::restoreSession,
                        logoutError = actionFailure?.takeIf { it.action == AccountEvent.SIGNED_OUT }?.message,
                    )
                }
                composable<SyncOverviewRoute> {
                    val vm: SyncOverviewViewModel = hiltViewModel()
                    val stocks by vm.stocks.collectAsStateWithLifecycle()
                    val recipes by vm.recipeCount.collectAsStateWithLifecycle()
                    SyncOverviewScreen(
                        stocks,
                        recipes,
                        user != null,
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        snackbarHost,
                    )
                }
                composable<LoginRoute> {
                    val loginFailure = actionFailure?.takeIf { it.action == AccountEvent.SIGNED_IN }
                    LoginScreen(
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        accountViewModel::login,
                        {
                            accountViewModel.clearErrors()
                            controller.navigate(RegisterRoute)
                        },
                        {
                            accountViewModel.clearErrors()
                            controller.navigate(RecoverRoute)
                        },
                        accountBusy,
                        accountErrors,
                        snackbarHost,
                        requestError = loginFailure?.message,
                        confirmationEmail = loginFailure?.confirmationEmail,
                        onConfirmEmail = { email ->
                            accountViewModel.clearErrors()
                            controller.navigate(CheckEmailRoute(email = email))
                        },
                        onCredentialsChanged = { accountViewModel.clearErrors() },
                    )
                }
                composable<RegisterRoute> {
                    RegisterScreen(
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        accountViewModel::register,
                        accountBusy,
                        accountErrors,
                        snackbarHost,
                        requestError = actionFailure?.takeIf { it.action == AccountEvent.NEEDS_CONFIRMATION }?.message,
                    )
                }
                composable<RecoverRoute> {
                    RecoverScreen(
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        accountViewModel::recover,
                        accountBusy,
                        accountErrors,
                        snackbarHost,
                        requestError = actionFailure?.takeIf { it.action == AccountEvent.RECOVERY_SENT }?.message,
                    )
                }
                composable<CheckEmailRoute> { entry ->
                    val route = entry.toRoute<CheckEmailRoute>()
                    val vm: EmailCodeViewModel = hiltViewModel()
                    val state by vm.state.collectAsStateWithLifecycle()
                    LaunchedEffect(vm) { vm.initialize(route.email, route.recovery) }
                    LaunchedEffect(vm) {
                        vm.messages.collect { snackbarState.showSnackbar(it, duration = SnackbarDuration.Long) }
                    }
                    val close = {
                        if (!state.busy) controller.popBackStack()
                        Unit
                    }
                    BackHandler { close() }
                    EmailCodeScreen(
                        state = state,
                        darkTheme = darkTheme,
                        onThemeChange = themeViewModel::setDarkTheme,
                        onBack = close,
                        onEmailChange = vm::changeEmail,
                        onVerify = vm::verify,
                        onResend = vm::resend,
                        onSave = vm::savePassword,
                        onLogin = {
                            controller.navigate(LoginRoute) { popUpTo<ProductsRoute> { inclusive = false } }
                        },
                        snackbarHost = snackbarHost,
                    )
                }
                composable<EditProfileRoute> {
                    EditProfileScreen(
                        user,
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        accountViewModel::updateName,
                        accountBusy,
                        accountErrors,
                        snackbarHost,
                        avatar = activeAvatar,
                        onSaveAvatar = accountViewModel::updateAvatar,
                        requestError = actionFailure?.takeIf { it.action == AccountEvent.PROFILE_UPDATED }?.message,
                    )
                }
                composable<SecurityRoute> {
                    SecurityScreen(
                        user,
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        accountViewModel::recover,
                        accountViewModel::deleteAccount,
                        accountBusy,
                        snackbarHost,
                        recoveryError = actionFailure?.takeIf { it.action == AccountEvent.RECOVERY_SENT }?.message,
                        deleteError = actionFailure?.takeIf { it.action == AccountEvent.ACCOUNT_DELETED }?.message,
                    )
                }
                composable<SettingsRoute> {
                    SettingsScreen(
                        settings,
                        darkTheme,
                        themeViewModel::setDarkTheme,
                        back,
                        themeViewModel::setTheme,
                        themeViewModel::setExpiryNotifications,
                        snackbarHost,
                    )
                }
            }
        }
    }
}
