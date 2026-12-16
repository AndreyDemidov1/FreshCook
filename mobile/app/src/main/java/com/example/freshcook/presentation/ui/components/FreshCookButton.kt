package com.example.freshcook.presentation.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Supported visual styles for the button component. */
enum class FreshCookButtonStyle {
    PRIMARY,
    SECONDARY,
}

/** Renders the button component using the supplied values and callbacks. */
@Composable
fun FreshCookButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    style: FreshCookButtonStyle = FreshCookButtonStyle.PRIMARY,
) {
    val colors =
        when (style) {
            FreshCookButtonStyle.PRIMARY -> {
                ButtonDefaults.buttonColors()
            }

            FreshCookButtonStyle.SECONDARY -> {
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                )
            }
        }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !isLoading) 0.985f else 1f,
        animationSpec = tween(durationMillis = 130, easing = FastOutSlowInEasing),
        label = "freshcook-button-press",
    )
    val textAlpha by animateFloatAsState(
        targetValue = if (isLoading) 0f else 1f,
        animationSpec = tween(durationMillis = 160),
        label = "freshcook-button-text",
    )

    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp).scale(pressScale),
        enabled = enabled && !isLoading,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(12.dp),
        colors = colors,
    ) {
        // Текст остаётся в разметке даже во время загрузки, поэтому ширина не меняется.
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.alpha(textAlpha),
            )
            Crossfade(
                targetState = isLoading,
                animationSpec = tween(durationMillis = 160),
                label = "freshcook-button-loading",
            ) { loading ->
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(19.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
