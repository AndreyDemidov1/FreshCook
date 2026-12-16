package com.example.freshcook.presentation.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.presentation.ui.theme.DarkSuccess
import com.example.freshcook.presentation.ui.theme.DarkSuccessContainer
import com.example.freshcook.presentation.ui.theme.DarkWarning
import com.example.freshcook.presentation.ui.theme.DarkWarningContainer
import com.example.freshcook.presentation.ui.theme.LightSuccess
import com.example.freshcook.presentation.ui.theme.LightSuccessContainer
import com.example.freshcook.presentation.ui.theme.LightWarning
import com.example.freshcook.presentation.ui.theme.LightWarningContainer

/** Status values used for freshness. */
enum class FreshnessStatus(
    @param:StringRes val labelRes: Int,
) {
    FRESH(R.string.svezhiy_produkt),
    EXPIRING(R.string.skoro_istechyot),
    EXPIRED(R.string.filter_expired),
    UNKNOWN(R.string.srok_ne_ukazan),
}

/** Общий цвет успеха: точка свежего продукта и галочка резервной копии. */
@Composable
internal fun freshCookSuccessColor(): Color = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) DarkSuccess else LightSuccess

/** Renders the status badge component using the supplied values and callbacks. */
@Composable
fun FreshCookStatusBadge(
    status: FreshnessStatus,
    modifier: Modifier = Modifier,
) {
    // Определяем яркость фактической темы, включая Preview и динамические цвета.
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val foreground: Color
    val background: Color

    when (status) {
        FreshnessStatus.FRESH -> {
            foreground = freshCookSuccessColor()
            background = if (dark) DarkSuccessContainer else LightSuccessContainer
        }

        FreshnessStatus.EXPIRING -> {
            foreground = if (dark) DarkWarning else LightWarning
            background = if (dark) DarkWarningContainer else LightWarningContainer
        }

        FreshnessStatus.EXPIRED -> {
            foreground = MaterialTheme.colorScheme.error
            background = MaterialTheme.colorScheme.errorContainer
        }

        FreshnessStatus.UNKNOWN -> {
            foreground = MaterialTheme.colorScheme.onSurfaceVariant
            background = MaterialTheme.colorScheme.surfaceVariant
        }
    }

    Row(
        modifier =
            modifier
                .background(background, RoundedCornerShape(12.dp))
                .border(
                    width = 1.dp,
                    color = foreground.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(12.dp),
                ).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Canvas(modifier = Modifier.size(8.dp)) { drawCircle(foreground) }
        Text(text = stringResource(status.labelRes), color = foreground, style = MaterialTheme.typography.bodyMedium)
    }
}
