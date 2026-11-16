package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Composable
private fun ProfileCardSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.width(360.dp).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FreshCookProfileCard(
                userName = null,
                email = null,
                state = FreshCookProfileState.GUEST,
            )
            FreshCookProfileCard(
                userName = "Пользователь",
                email = "user@example.com",
                state = FreshCookProfileState.SIGNED_IN,
            )
            FreshCookProfileCard(
                userName = "Пользователь",
                email = "user@example.com",
                state = FreshCookProfileState.SYNCING,
            )
            FreshCookProfileCard(
                userName = "Пользователь",
                email = "user@example.com",
                state = FreshCookProfileState.ERROR,
            )
        }
    }
}

@Preview(name = "Profile cards – Light", showBackground = true)
@Composable
private fun ProfileCardsLightPreview() {
    FreshCookTheme(darkTheme = false) { ProfileCardSamples() }
}

@Preview(name = "Profile cards – Dark", showBackground = true)
@Composable
private fun ProfileCardsDarkPreview() {
    FreshCookTheme(darkTheme = true) { ProfileCardSamples() }
}
