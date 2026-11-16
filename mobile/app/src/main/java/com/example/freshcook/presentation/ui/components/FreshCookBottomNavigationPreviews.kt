package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Composable
private fun BottomNavigationSamples() {
    var selectedTab by remember { mutableStateOf(FreshCookTab.PRODUCTS) }
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            FreshCookBottomNavigation(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
            )
        }
    }
}

@Preview(name = "Navigation – Light", showBackground = true, widthDp = 390)
@Composable
private fun BottomNavigationLightPreview() {
    FreshCookTheme(darkTheme = false) { BottomNavigationSamples() }
}

@Preview(name = "Navigation – Dark", showBackground = true, widthDp = 390)
@Composable
private fun BottomNavigationDarkPreview() {
    FreshCookTheme(darkTheme = true) { BottomNavigationSamples() }
}
