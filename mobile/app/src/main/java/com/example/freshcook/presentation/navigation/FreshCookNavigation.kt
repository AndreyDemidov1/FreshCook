package com.example.freshcook.presentation.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.freshcook.domain.model.AppThemeMode
import com.example.freshcook.presentation.products.ProductsScreen
import com.example.freshcook.presentation.products.ProductsViewModel
import com.example.freshcook.presentation.recipes.RecipeDetailsScreen
import com.example.freshcook.presentation.recipes.RecipeDetailsViewModel
import com.example.freshcook.presentation.recipes.RecipesScreen
import com.example.freshcook.presentation.recipes.RecipesViewModel
import com.example.freshcook.presentation.shopping.ShoppingScreen
import com.example.freshcook.presentation.shopping.ShoppingViewModel
import com.example.freshcook.presentation.theme.ThemeViewModel
import com.example.freshcook.presentation.ui.components.FreshCookTab
import com.example.freshcook.presentation.ui.theme.FreshCookTheme
import kotlinx.coroutines.launch

@Composable
fun FreshCookApp(themeViewModel: ThemeViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val settings by themeViewModel.settings.collectAsStateWithLifecycle()
    val darkTheme =
        when (settings.themeMode) {
            AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            AppThemeMode.LIGHT -> false
            AppThemeMode.DARK -> true
        }
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()
    val snackbarHost: @Composable () -> Unit = {
        SnackbarHost(snackbarHostState) { data ->
            Snackbar(
                data,
                shape = RoundedCornerShape(12.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                actionColor = MaterialTheme.colorScheme.primary,
            )
        }
    }
    val unavailableProfile = {
        snackbarScope.launch {
            snackbarHostState.showSnackbar("Профиль будет доступен в практике №19", duration = SnackbarDuration.Short)
        }
        Unit
    }
    val unavailableProductForm = {
        snackbarScope.launch {
            snackbarHostState.showSnackbar(
                "Форму добавления продукта подключим в практике №19",
                duration = SnackbarDuration.Short,
            )
        }
        Unit
    }
    val navigateTab: (FreshCookTab) -> Unit = { tab ->
        val route: Any? =
            when (tab) {
                FreshCookTab.PRODUCTS -> ProductsRoute
                FreshCookTab.RECIPES -> RecipesRoute
                FreshCookTab.SHOPPING -> ShoppingRoute
                FreshCookTab.CALENDAR -> null
            }
        if (route != null) {
            navController.navigate(route) {
                popUpTo<ProductsRoute> { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }
    LaunchedEffect(themeViewModel) {
        themeViewModel.errors.collect { error ->
            snackbarHostState.showSnackbar(error, duration = SnackbarDuration.Short)
        }
    }
    LaunchedEffect(navController) {
        navController.currentBackStackEntryFlow.collect {
            snackbarHostState.currentSnackbarData?.dismiss()
        }
    }
    FreshCookTheme(darkTheme = darkTheme) {
        // Сохраняем фон текущей темы, пока NavHost плавно переключает экраны.
        // Стандартные fade-переходы NavHost (как в старой светлой теме) не показывают белое окно.
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            NavHost(
                navController = navController,
                startDestination = ProductsRoute,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable<ProductsRoute> {
                    val viewModel: ProductsViewModel = hiltViewModel()
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    ProductsScreen(
                        uiState = uiState,
                        darkTheme = darkTheme,
                        showAll = false,
                        onThemeChange = themeViewModel::setDarkTheme,
                        onShowAll = { navController.navigate(AllProductsRoute) },
                        onBack = {},
                        onRetry = viewModel::retry,
                        onAddProduct = unavailableProductForm,
                        onProfileClick = unavailableProfile,
                        onTabSelected = navigateTab,
                        snackbarHost = snackbarHost,
                    )
                }
                composable<AllProductsRoute> {
                    val viewModel: ProductsViewModel = hiltViewModel()
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    ProductsScreen(
                        uiState = uiState,
                        darkTheme = darkTheme,
                        showAll = true,
                        onThemeChange = themeViewModel::setDarkTheme,
                        onShowAll = {},
                        onBack = { navController.popBackStack() },
                        onRetry = viewModel::retry,
                        onAddProduct = unavailableProductForm,
                        onProfileClick = unavailableProfile,
                        onTabSelected = navigateTab,
                        snackbarHost = snackbarHost,
                    )
                }
                composable<RecipesRoute> {
                    val viewModel: RecipesViewModel = hiltViewModel()
                    val state by viewModel.uiState.collectAsStateWithLifecycle()
                    LaunchedEffect(viewModel) { viewModel.reloadSaved() }
                    LaunchedEffect(viewModel) {
                        viewModel.messages.collect { message ->
                            snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Short)
                        }
                    }
                    RecipesScreen(
                        state = state,
                        darkTheme = darkTheme,
                        onThemeChange = themeViewModel::setDarkTheme,
                        onProfileClick = unavailableProfile,
                        onTabSelected = navigateTab,
                        onQueryChange = viewModel::onQueryChange,
                        onSearch = viewModel::search,
                        onOpenRecipe = { id -> navController.navigate(RecipeDetailsRoute(id)) },
                        snackbarHost = snackbarHost,
                    )
                }
                composable<RecipeDetailsRoute> {
                    val viewModel: RecipeDetailsViewModel = hiltViewModel()
                    val state by viewModel.uiState.collectAsStateWithLifecycle()
                    LaunchedEffect(viewModel) {
                        viewModel.messages.collect { message ->
                            snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Short)
                        }
                    }
                    RecipeDetailsScreen(
                        state = state,
                        darkTheme = darkTheme,
                        onThemeChange = themeViewModel::setDarkTheme,
                        onProfileClick = unavailableProfile,
                        onBack = { navController.popBackStack() },
                        onTabSelected = navigateTab,
                        onPortionsChange = viewModel::changePortions,
                        onAddToPlan = viewModel::addToPlan,
                        onRetry = viewModel::reload,
                        snackbarHost = snackbarHost,
                    )
                }
                composable<ShoppingRoute> {
                    val viewModel: ShoppingViewModel = hiltViewModel()
                    val state by viewModel.uiState.collectAsStateWithLifecycle()
                    LaunchedEffect(viewModel) {
                        viewModel.messages.collect { message ->
                            snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Short)
                        }
                    }
                    ShoppingScreen(
                        state = state,
                        darkTheme = darkTheme,
                        onThemeChange = themeViewModel::setDarkTheme,
                        onProfileClick = unavailableProfile,
                        onTabSelected = navigateTab,
                        onAddManual = viewModel::addManual,
                        onCheckedChange = viewModel::setChecked,
                        onDelete = viewModel::delete,
                        onRefreshGenerated = viewModel::refreshGenerated,
                        snackbarHost = snackbarHost,
                    )
                }
            }
        }
    }
}
