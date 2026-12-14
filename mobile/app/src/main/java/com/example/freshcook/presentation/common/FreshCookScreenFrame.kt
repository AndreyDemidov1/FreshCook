package com.example.freshcook.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.freshcook.presentation.ui.components.FreshCookBottomNavigation
import com.example.freshcook.presentation.ui.components.FreshCookTab
import com.example.freshcook.presentation.ui.components.FreshCookTopAppBar

/** Общая разметка экрана: шапка, прокрутка, опционально навигация. */
@Composable
fun FreshCookScreenFrame(
    title: String,
    subtitle: String,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    selectedTab: FreshCookTab? = null,
    onTabSelected: (FreshCookTab) -> Unit = {},
    onProfileClick: (() -> Unit)? = null,
    snackbarHost: @Composable () -> Unit = {},
    content: LazyListScope.() -> Unit,
) {
    FreshCookAdaptiveScaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = snackbarHost,
        hasBottomNavigation = selectedTab != null,
        topBar = {
            FreshCookTopAppBar(
                title = title,
                subtitle = subtitle,
                darkTheme = darkTheme,
                onThemeChange = onThemeChange,
                onBackClick = onBack,
                showProfileAction = onProfileClick != null,
                onProfileClick = onProfileClick,
            )
        },
        bottomBar = {
            if (selectedTab != null) {
                FreshCookBottomNavigation(
                    selectedTab = selectedTab,
                    onTabSelected = onTabSelected,
                )
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().dismissKeyboardOnTap().padding(padding),
            contentPadding =
                PaddingValues(
                    start = 22.dp,
                    end = 22.dp,
                    top = if (LocalCompactHeight.current) 8.dp else 24.dp,
                    bottom = if (LocalCompactHeight.current) 16.dp else 32.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content,
        )
    }
}
