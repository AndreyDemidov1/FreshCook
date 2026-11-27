package com.example.freshcook.presentation.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.freshcook.R

@Composable
fun FreshCookThemeToggle(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = { onDarkThemeChange(!darkTheme) },
        modifier = modifier.size(36.dp),
        shape = RoundedCornerShape(11.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Crossfade(
                targetState = darkTheme,
                animationSpec = tween(durationMillis = 220),
                label = "theme-toggle-icon",
            ) { isDark ->
                Icon(
                    painter = painterResource(if (isDark) R.drawable.ic_sun else R.drawable.ic_moon),
                    contentDescription = if (isDark) "Включить светлую тему" else "Включить тёмную тему",
                    modifier = Modifier.size(22.dp),
                    tint = if (isDark) MaterialTheme.colorScheme.primary else Color.Unspecified,
                )
            }
        }
    }
}
