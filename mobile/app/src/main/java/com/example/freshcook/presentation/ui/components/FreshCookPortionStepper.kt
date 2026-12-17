package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.freshcook.R

/** Renders the portion stepper component using the supplied values and callbacks. */
@Composable
fun FreshCookPortionStepper(
    portions: Int,
    onPortionsChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minPortions: Int = 1,
    maxPortions: Int = 99,
    enabled: Boolean = true,
) {
    val texts = LocalResources.current
    val numberWidth = (58 * LocalDensity.current.fontScale.coerceAtLeast(1f)).coerceAtMost(90f).dp
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(texts.getString(R.string.servings), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            IconButton(
                onClick = { onPortionsChange((portions - 1).coerceAtLeast(minPortions)) },
                enabled =
                    enabled && portions > minPortions,
            ) {
                Icon(
                    painterResource(R.drawable.ic_minus),
                    contentDescription = texts.getString(R.string.decrease_servings),
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Surface(
                modifier = Modifier.width(numberWidth), // Даже при 10–99 порциях ширина не меняется.
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Text(
                    "$portions",
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            IconButton(
                onClick = { onPortionsChange((portions + 1).coerceAtMost(maxPortions)) },
                enabled = enabled && portions < maxPortions,
            ) {
                Icon(
                    painterResource(R.drawable.ic_black_plus),
                    contentDescription = texts.getString(R.string.increase_servings),
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
