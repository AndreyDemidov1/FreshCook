package com.example.freshcook.presentation.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.freshcook.R

/** Отмечаемая категория данных резервной копии; состояние хранится снаружи. */
@Composable
fun FreshCookSelectionRow(
    label: String,
    @DrawableRes iconRes: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val texts = LocalResources.current
    val selectionDescription =
        if (checked) texts.getString(R.string.freshcook_selected) else texts.getString(R.string.freshcook_not_selected)
    Surface(
        onClick = { onCheckedChange(!checked) },
        enabled = enabled,
        modifier = modifier.fillMaxWidth().semantics { stateDescription = selectionDescription },
        shape = RoundedCornerShape(13.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint =
                    when (iconRes) {
                        R.drawable.ic_fridge,
                        R.drawable.ic_recipe,
                        R.drawable.ic_bag,
                        R.drawable.ic_bell,
                        -> MaterialTheme.colorScheme.secondary

                        else -> freshCookIconTintForTheme(iconRes)
                    },
            )
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Icon(
                painter = painterResource(if (checked) R.drawable.ic_check_large else R.drawable.ic_circle_large),
                contentDescription = null,
                modifier = Modifier.size(19.dp),
                tint =
                    if (checked) {
                        freshCookSuccessColor()
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
            )
        }
    }
}
