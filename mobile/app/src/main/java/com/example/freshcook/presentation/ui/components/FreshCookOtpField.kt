package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.domain.model.EMAIL_CODE_LENGTH

/** Six visual cells backed by one editable field, including normal clipboard input. */
@Composable
fun FreshCookOtpField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
) {
    val texts = LocalResources.current
    var focused by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val activeIndex = value.length.coerceAtMost(EMAIL_CODE_LENGTH - 1)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            texts.getString(R.string.verification_code),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        BasicTextField(
            value = value,
            onValueChange = { input ->
                onValueChange(input.filter { it in '0'..'9' }.take(EMAIL_CODE_LENGTH))
            },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused }
                    .semantics { contentDescription = texts.getString(R.string.verification_code_description, EMAIL_CODE_LENGTH) },
            enabled = enabled,
            singleLine = true,
            textStyle = MaterialTheme.typography.titleLarge.copy(color = Color.Transparent),
            cursorBrush = SolidColor(Color.Transparent),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            decorationBox = { innerTextField ->
                Box {
                    Row(
                        modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        repeat(EMAIL_CODE_LENGTH) { index ->
                            val active = focused && index == activeIndex
                            val borderColor =
                                when {
                                    !enabled -> colors.outline.copy(alpha = 0.38f)
                                    !error.isNullOrBlank() -> colors.error
                                    active || index < value.length -> colors.primary
                                    else -> colors.outline
                                }
                            Box(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .heightIn(min = 56.dp)
                                        .border(if (active) 2.dp else 1.dp, borderColor, RoundedCornerShape(8.dp))
                                        .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = value.getOrNull(index)?.toString() ?: "",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurface.copy(alpha = if (enabled) 1f else 0.38f),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier.matchParentSize().alpha(0f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        innerTextField()
                    }
                }
            },
        )
        if (!error.isNullOrBlank()) {
            Text(error, style = MaterialTheme.typography.bodySmall, color = colors.error)
        }
    }
}
