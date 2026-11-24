package com.example.freshcook.presentation.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.freshcook.domain.model.AppThemeMode
import com.example.freshcook.presentation.products.ProductsScreen
import com.example.freshcook.presentation.products.ProductsViewModel
import com.example.freshcook.presentation.theme.ThemeViewModel
import com.example.freshcook.presentation.ui.theme.FreshCookTheme
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/** Только реальные маршруты. Остальные вкладки добавим вместе с соответствующими экранами. */
private object Destinations {
    const val PRODUCTS = "products"
    const val ALL_PRODUCTS = "products/all"
}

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
    LaunchedEffect(themeViewModel) {
        themeViewModel.errors.collect { error -> snackbarHostState.showSnackbar(error) }
    }
    FreshCookTheme(darkTheme = darkTheme) {
        NavHost(navController = navController, startDestination = Destinations.PRODUCTS) {
            composable(Destinations.PRODUCTS) {
                val viewModel: ProductsViewModel = hiltViewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                ProductsScreen(
                    uiState = uiState,
                    darkTheme = darkTheme,
                    showAll = false,
                    onThemeChange = themeViewModel::setDarkTheme,
                    onShowAll = { navController.navigate(Destinations.ALL_PRODUCTS) },
                    onBack = {},
                    onRetry = viewModel::retry,
                    onAddProduct = {
                        snackbarScope.launch {
                            snackbarHostState.showSnackbar("Добавление продукта будет доступно после реализации формы")
                        }
                    },
                    onProfileClick = {
                        snackbarScope.launch {
                            snackbarHostState.showSnackbar("Профиль пока недоступен")
                        }
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                )
            }
            composable(Destinations.ALL_PRODUCTS) {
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
                    onAddProduct = {
                        snackbarScope.launch {
                            snackbarHostState.showSnackbar("Добавление продукта будет доступно после реализации формы")
                        }
                    },
                    onProfileClick = {
                        snackbarScope.launch {
                            snackbarHostState.showSnackbar("Профиль пока недоступен")
                        }
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                )
            }
        }
    }
}
