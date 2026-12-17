package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.freshcook.R

/** Renders the shopping item row component using the supplied values and callbacks. */
@Composable
fun FreshCookShoppingItemRow(
    name: String,
    quantityText: String,
    checked: Boolean,
    isManual: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    checkboxEnabled: Boolean = true,
    onDelete: (() -> Unit)? = null,
) {
    val texts = LocalResources.current
    val largeText = LocalDensity.current.fontScale >= 1.3f
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = checkboxEnabled,
                modifier = Modifier.semantics { contentDescription = name },
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (checked) TextDecoration.LineThrough else null,
                )
                Text(
                    text = if (isManual) texts.getString(R.string.dobavleno_vruchnuyu) else texts.getString(R.string.iz_plana_blyud),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (largeText) Text(text = quantityText, style = MaterialTheme.typography.bodyMedium)
            }
            if (!largeText) Text(text = quantityText, style = MaterialTheme.typography.bodyMedium)
            if (onDelete != null && !largeText) {
                TextButton(onClick = onDelete) {
                    Text(texts.getString(R.string.delete), color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        if (largeText && onDelete != null) {
            TextButton(onClick = onDelete, modifier = Modifier.align(Alignment.End)) {
                Text(texts.getString(R.string.delete), color = MaterialTheme.colorScheme.primary)
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
    }
}
