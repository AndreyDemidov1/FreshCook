package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.freshcook.R

/** Визуальный статус резервной копии. Компонент НЕ запускает синхронизацию. */
enum class FreshCookSyncState { NOT_CONNECTED, SYNCING, COMPLETED, ERROR }

/** Renders the sync status card component using the supplied values and callbacks. */
@Composable
fun FreshCookSyncStatusCard(
    state: FreshCookSyncState,
    modifier: Modifier = Modifier,
    statusText: String? = null,
) {
    val texts = LocalResources.current
    val description =
        statusText ?: when (state) {
            FreshCookSyncState.NOT_CONNECTED -> texts.getString(R.string.sostoyanie_trebuetsya_podklyuchenie)
            FreshCookSyncState.SYNCING -> texts.getString(R.string.sostoyanie_sinkhronizatsiya)
            FreshCookSyncState.COMPLETED -> texts.getString(R.string.sostoyanie_kopiya_sokhranena)
            FreshCookSyncState.ERROR -> texts.getString(R.string.sostoyanie_oshibka_sinkhronizatsii)
        }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (state == FreshCookSyncState.SYNCING) {
                CircularProgressIndicator(modifier = Modifier.size(38.dp), strokeWidth = 3.dp)
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_sync),
                    contentDescription = null,
                    modifier = Modifier.size(38.dp),
                    tint = freshCookIconTintForTheme(R.drawable.ic_sync),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(
                    texts.getString(R.string.oblachnaya_kopiya),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    description,
                    style = MaterialTheme.typography.bodyMedium,
                    color =
                        if (state == FreshCookSyncState.ERROR) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
            }
        }
    }
}
