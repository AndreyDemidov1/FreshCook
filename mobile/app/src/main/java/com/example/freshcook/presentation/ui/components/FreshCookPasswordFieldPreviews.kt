package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

@Composable
private fun PasswordSamples(startVisible: Boolean) {
    var passwordVisible by rememberSaveable { mutableStateOf(startVisible) }
    var password by rememberSaveable { mutableStateOf("FreshCook123!") }
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.width(350.dp).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PasswordFieldContent(
                value = password,
                onValueChange = { password = it },
                label = "Пароль",
                passwordVisible = passwordVisible,
                onVisibilityChange = { passwordVisible = it },
            )
        }
    }
}

@Preview(name = "Пароль скрыт · светлая", showBackground = true)
@Composable
private fun PasswordHiddenLightPreview() {
    FreshCookTheme(darkTheme = false) { PasswordSamples(startVisible = false) }
}

@Preview(name = "Пароль виден · светлая", showBackground = true)
@Composable
private fun PasswordVisibleLightPreview() {
    FreshCookTheme(darkTheme = false) { PasswordSamples(startVisible = true) }
}

@Preview(name = "Пароль скрыт · тёмная", showBackground = true)
@Composable
private fun PasswordHiddenDarkPreview() {
    FreshCookTheme(darkTheme = true) { PasswordSamples(startVisible = false) }
}

@Preview(name = "Пароль виден · тёмная", showBackground = true)
@Composable
private fun PasswordVisibleDarkPreview() {
    FreshCookTheme(darkTheme = true) { PasswordSamples(startVisible = true) }
}
