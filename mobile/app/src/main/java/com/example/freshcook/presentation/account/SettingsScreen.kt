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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.freshcook.domain.model.AppThemeMode
import com.example.freshcook.domain.model.UserSettings
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle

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
    val notifications = rememberExpiryNotificationControls(settings.expiryNotificationsEnabled, onExpiryNotifications)
    FreshCookScreenFrame(
        title = "Настройки",
        subtitle = "Приложение под тебя",
        darkTheme = darkTheme,
        onThemeChange = onThemeChange,
        onBack = onBack,
        snackbarHost = snackbarHost,
        content = {
            item { SettingsHeading("Внешний вид") }
            item {
                SettingsCard {
                    listOf(
                        AppThemeMode.SYSTEM to "Как в системе",
                        AppThemeMode.LIGHT to "Светлая",
                        AppThemeMode.DARK to "Тёмная",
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
            item { SettingsHeading("Уведомления") }
            item {
                SettingsCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("Напоминания о сроках", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Проверка сроков примерно раз в сутки",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = notifications.checked, onCheckedChange = notifications.toggle)
                    }
                }
            }
            item {
                Text(
                    if (notifications.blocked) {
                        "Разреши уведомления в системных настройках или включи переключатель."
                    } else {
                        "Напоминания за 3 дня до срока и о просроченных продуктах. " +
                            "Android может отложить фоновую проверку."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (notifications.blocked) {
                item {
                    FreshCookButton(
                        "Настройки уведомлений",
                        notifications.openSettings,
                        Modifier.fillMaxWidth(),
                        style = FreshCookButtonStyle.SECONDARY,
                    )
                }
            }
            if (notifications.checked) {
                item {
                    FreshCookButton(
                        "Проверить сроки сейчас",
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
            item { SettingsHeading("Продукты") }
            item { SettingsInfo("Единицы измерения", "Граммы, килограммы, миллилитры, литры и штуки") }
            item { SettingsInfo("Места хранения", "Холодильник, морозилка, кладовая") }
            item { SettingsHeading("Приложение") }
            item { SettingsInfo("О FreshCook", "Продукты, рецепты и покупки — локально и офлайн") }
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
