package com.example.freshcook.presentation.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.domain.model.AppThemeMode
import com.example.freshcook.domain.model.UserSettings
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle

/** Renders the settings screen from the supplied state and event callbacks. */
@Composable
fun SettingsScreen(
    settings: UserSettings,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onModeChange: (AppThemeMode) -> Unit,
    onExpiryNotifications: (Boolean) -> Unit,
    snackbarHost: @Composable () -> Unit,
) {
    val texts = LocalResources.current
    val notifications = rememberExpiryNotificationControls(settings.expiryNotificationsEnabled, onExpiryNotifications)
    FreshCookScreenFrame(
        title = texts.getString(R.string.settings),
        subtitle = texts.getString(R.string.prilozhenie_pod_tebya),
        darkTheme = darkTheme,
        onThemeChange = onThemeChange,
        onBack = onBack,
        snackbarHost = snackbarHost,
        content = {
            item { SettingsHeading(texts.getString(R.string.vneshniy_vid)) }
            item {
                SettingsCard {
                    listOf(
                        AppThemeMode.SYSTEM to texts.getString(R.string.kak_v_sisteme),
                        AppThemeMode.LIGHT to texts.getString(R.string.svetlaya),
                        AppThemeMode.DARK to texts.getString(R.string.tyomnaya),
                    ).forEach { (mode, title) ->
                        Surface(onClick = { onModeChange(mode) }, color = MaterialTheme.colorScheme.surface) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                RadioButton(selected = settings.themeMode == mode, onClick = null)
                                Text(title, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }
            item { SettingsHeading(texts.getString(R.string.uvedomleniya)) }
            item {
                SettingsCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(texts.getString(R.string.napominaniya_o_srokakh), style = MaterialTheme.typography.bodyLarge)
                            Text(
                                texts.getString(R.string.proverka_srokov_primerno_raz),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = notifications.checked,
                            onCheckedChange = notifications.toggle,
                            modifier = Modifier.semantics { contentDescription = texts.getString(R.string.napominaniya_o_srokakh) },
                        )
                    }
                }
            }
            item {
                Text(
                    if (notifications.blocked) {
                        texts.getString(R.string.razreshi_uvedomleniya_v_sistemnykh)
                    } else {
                        texts.getString(R.string.napominaniya_za_dnya_do) +
                            texts.getString(R.string.android_mozhet_otlozhit_fonovuyu)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (notifications.blocked) {
                item {
                    FreshCookButton(
                        texts.getString(R.string.nastroyki_uvedomleniy),
                        notifications.openSettings,
                        Modifier.fillMaxWidth(),
                        style = FreshCookButtonStyle.SECONDARY,
                    )
                }
            }
            if (notifications.checked) {
                item {
                    FreshCookButton(
                        texts.getString(R.string.proverit_sroki_seychas),
                        notifications.checkNow,
                        Modifier.fillMaxWidth(),
                        isLoading = notifications.checking,
                        style = FreshCookButtonStyle.SECONDARY,
                    )
                }
                notifications.message?.let { message ->
                    item {
                        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item { SettingsHeading(texts.getString(R.string.products)) }
            item {
                SettingsInfo(
                    texts.getString(R.string.edinitsy_izmereniya),
                    texts.getString(R.string.grammy_kilogrammy_millilitry_litry),
                )
            }
            item { SettingsInfo(texts.getString(R.string.mesta_khraneniya), texts.getString(R.string.kholodilnik_morozilka_kladovaya)) }
            item { SettingsHeading(texts.getString(R.string.prilozhenie)) }
            item { SettingsInfo(texts.getString(R.string.o_freshcook), texts.getString(R.string.produkty_retsepty_i_pokupki)) }
        },
    )
}

@Composable
private fun SettingsHeading(value: String) {
    Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) { Column(content = { content() }) }
}

@Composable
private fun SettingsInfo(
    title: String,
    description: String,
) {
    SettingsCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
