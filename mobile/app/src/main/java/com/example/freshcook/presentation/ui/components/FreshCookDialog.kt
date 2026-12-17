package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.freshcook.R
import com.example.freshcook.presentation.common.LocalCompactHeight

/** Общий диалог приложения: без стандартного фиолетового оттенка Material 3. */
@Composable
fun FreshCookDialog(
    title: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable () -> Unit,
) {
    val texts = LocalResources.current
    FreshCookDialogSurface(onDismiss = onDismiss) { compactHeight ->
        Column(verticalArrangement = Arrangement.spacedBy(if (compactHeight) 10.dp else 18.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            content()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                ) {
                    Text(texts.getString(R.string.cancel))
                }
                FreshCookButton(
                    text = confirmText,
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** A bounded, single-scroll dialog that also works with a short window or open keyboard. */
@Composable
internal fun FreshCookDialogSurface(
    onDismiss: () -> Unit,
    containerColor: Color = MaterialTheme.colorScheme.background,
    showBorder: Boolean = true,
    content: @Composable (Boolean) -> Unit,
) {
    val windowSize = LocalWindowInfo.current.containerSize
    val windowHeight = with(LocalDensity.current) { windowSize.height.toDp() }
    val shortWindow = LocalCompactHeight.current || windowHeight < 480.dp
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = !shortWindow),
    ) {
        BoxWithConstraints(
            modifier = Modifier.padding(horizontal = if (shortWindow) 16.dp else 0.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            val compactHeight = shortWindow || maxHeight < 480.dp
            Surface(
                modifier = Modifier.widthIn(max = if (compactHeight) 520.dp else 400.dp).fillMaxWidth(),
                color = containerColor,
                tonalElevation = 0.dp,
                shape = RoundedCornerShape(18.dp),
                border =
                    if (showBorder) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
                    } else {
                        null
                    },
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(if (compactHeight) 12.dp else 20.dp),
                ) {
                    CompositionLocalProvider(LocalCompactHeight provides compactHeight) {
                        content(compactHeight)
                    }
                }
            }
        }
    }
}
