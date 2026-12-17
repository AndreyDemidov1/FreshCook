package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

/** Все четыре визуальных состояния карточки синхронизации. */
@Composable
private fun SyncStatusSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FreshCookSyncStatusCard(state = FreshCookSyncState.NOT_CONNECTED)
            FreshCookSyncStatusCard(state = FreshCookSyncState.SYNCING)
            FreshCookSyncStatusCard(state = FreshCookSyncState.COMPLETED)
            FreshCookSyncStatusCard(state = FreshCookSyncState.ERROR)
        }
    }
}

@Preview(name = "Sync status – Light", showBackground = true, widthDp = 390)
@Composable
private fun SyncStatusLightPreview() {
    FreshCookTheme(darkTheme = false) { SyncStatusSamples() }
}

@Preview(name = "Sync status – Dark", showBackground = true, widthDp = 390)
@Composable
private fun SyncStatusDarkPreview() {
    FreshCookTheme(darkTheme = true) { SyncStatusSamples() }
}
