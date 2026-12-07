package com.example.freshcook.presentation.account

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.common.russianPlural
import com.example.freshcook.presentation.ui.components.FreshCookSyncState
import com.example.freshcook.presentation.ui.components.FreshCookSyncStatusCard

@Composable
fun SyncOverviewScreen(
    stockCount: Int,
    recipeCount: Int,
    signedIn: Boolean,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    snackbarHost: @Composable () -> Unit,
) {
    FreshCookScreenFrame(
        title = "Синхронизация",
        subtitle = "Хранение и сохранность данных",
        darkTheme = darkTheme,
        onThemeChange = onThemeChange,
        onBack = onBack,
        snackbarHost = snackbarHost,
        content = {
            item {
                FreshCookSyncStatusCard(
                    state = FreshCookSyncState.NOT_CONNECTED,
                    statusText = "Облачная синхронизация ещё не подключена",
                )
            }
            item {
                Text(
                    "На этом устройстве: $stockCount " +
                        russianPlural(stockCount, "партия", "партии", "партий") +
                        " продуктов, $recipeCount " +
                        russianPlural(recipeCount, "сохранённый рецепт", "сохранённых рецепта", "сохранённых рецептов") +
                        " каталога.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            item {
                Text(
                    if (signedIn) {
                        "Вход выполнен. Данные в Room пока остаются локальными и не выгружаются в Supabase."
                    } else {
                        "Вход в аккаунт потребуется для будущей облачной синхронизации. " +
                            "Сейчас продукты и рецепты доступны без интернета."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}
