package com.example.freshcook.presentation.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.freshcook.R
import com.example.freshcook.presentation.common.LocalCompactHeight

/** Общий выпадающий список единиц для добавления продуктов и рецептов. */
@Composable
fun FreshCookUnitSelector(
    unit: String,
    onUnitChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    units: List<String> = listOf("г", "кг", "мл", "л", "шт."),
    enabled: Boolean = true,
    label: String = stringResource(R.string.unit_short),
) {
    var expanded by remember { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 90f else -90f,
        animationSpec = tween(durationMillis = 180),
        label = "unit-selector-arrow",
    )
    var selectorWidthPx by remember { mutableIntStateOf(0) }
    val selectorWidth = with(LocalDensity.current) { selectorWidthPx.toDp() }
    val windowSize = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    val windowHeight = with(density) { windowSize.height.toDp() }
    val windowWidth = with(density) { windowSize.width.toDp() }
    val compactHeight = LocalCompactHeight.current || windowHeight < 480.dp
    val menuWidth =
        if (compactHeight || windowWidth >= 600.dp) {
            selectorWidth.coerceIn(112.dp, 320.dp)
        } else {
            selectorWidth
        }
    val menuHeight = if (compactHeight) 192.dp else 300.dp
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val interactive = enabled && units.isNotEmpty()
    val contentColor =
        if (enabled) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        }
    val iconColor =
        if (enabled) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
        }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        FreshCookQuantityLabel(label)
        Box(
            modifier =
                Modifier.fillMaxWidth().onGloballyPositioned { coordinates ->
                    selectorWidthPx = coordinates.size.width
                },
        ) {
            Surface(
                onClick = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    expanded = true
                },
                enabled = interactive,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .semantics { contentDescription = "$label: $unit" },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = unit,
                        color = contentColor,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    // В проекте уже есть ресурс стрелки влево. Поворачиваем его вниз.
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_left),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp).rotate(arrowRotation),
                        tint = iconColor,
                    )
                }
            }
            // Ограничиваем ширину меню на широких экранах.
            DropdownMenu(
                expanded = expanded && interactive,
                onDismissRequest = { expanded = false },
                modifier = (if (selectorWidthPx > 0) Modifier.width(menuWidth) else Modifier).heightIn(max = menuHeight),
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                units.forEachIndexed { index, option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onUnitChange(option)
                            expanded = false
                        },
                    )
                    if (index < units.lastIndex) {
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

/** Renders the quantity label component using the supplied values and callbacks. */
@Composable
internal fun FreshCookQuantityLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
