package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.freshcook.presentation.ui.theme.DarkSuccess
import com.example.freshcook.presentation.ui.theme.DarkSuccessContainer
import com.example.freshcook.presentation.ui.theme.DarkWarning
import com.example.freshcook.presentation.ui.theme.DarkWarningContainer
import com.example.freshcook.presentation.ui.theme.LightSuccess
import com.example.freshcook.presentation.ui.theme.LightSuccessContainer
import com.example.freshcook.presentation.ui.theme.LightWarning
import com.example.freshcook.presentation.ui.theme.LightWarningContainer

/** Короткое пояснение без заголовка; не заменяет FreshCookInfoBanner. */
enum class FreshCookNoticeType { INFO, WARNING, SUCCESS, ERROR }

/** Renders the notice component using the supplied values and callbacks. */
@Composable
fun FreshCookNotice(
    message: String,
    modifier: Modifier = Modifier,
    type: FreshCookNoticeType = FreshCookNoticeType.INFO,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val background: Color
    val foreground: Color
    when (type) {
        FreshCookNoticeType.INFO -> {
            background = MaterialTheme.colorScheme.secondaryContainer
            foreground = MaterialTheme.colorScheme.onSurfaceVariant
        }

        FreshCookNoticeType.WARNING -> {
            background = if (isDark) DarkWarningContainer else LightWarningContainer
            foreground = if (isDark) DarkWarning else LightWarning
        }

        FreshCookNoticeType.SUCCESS -> {
            background = if (isDark) DarkSuccessContainer else LightSuccessContainer
            foreground = if (isDark) DarkSuccess else LightSuccess
        }

        FreshCookNoticeType.ERROR -> {
            background = MaterialTheme.colorScheme.errorContainer
            foreground = MaterialTheme.colorScheme.error
        }
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = background,
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = foreground,
        )
    }
}
