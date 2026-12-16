package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Supported visual styles for the banner component. */
enum class FreshCookBannerStyle { ATTENTION, INFO }

/** Renders the info banner component using the supplied values and callbacks. */
@Composable
fun FreshCookInfoBanner(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    style: FreshCookBannerStyle = FreshCookBannerStyle.ATTENTION,
) {
    val containerColor: Color =
        if (style == FreshCookBannerStyle.ATTENTION) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        }
    val contentColor =
        if (style == FreshCookBannerStyle.ATTENTION) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = contentColor)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = contentColor.copy(alpha = 0.9f))
        }
    }
}
