package com.example.freshcook.presentation.account

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import com.example.freshcook.R
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.common.russianPlural
import com.example.freshcook.presentation.ui.components.FreshCookSyncState
import com.example.freshcook.presentation.ui.components.FreshCookSyncStatusCard

/** Renders the sync overview screen from the supplied state and event callbacks. */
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
    val texts = LocalResources.current
    FreshCookScreenFrame(
        title = texts.getString(R.string.sync),
        subtitle = texts.getString(R.string.khranenie_i_sokhrannost_dannykh),
        darkTheme = darkTheme,
        onThemeChange = onThemeChange,
        onBack = onBack,
        snackbarHost = snackbarHost,
        content = {
            item {
                FreshCookSyncStatusCard(
                    state = FreshCookSyncState.NOT_CONNECTED,
                    statusText = texts.getString(R.string.oblachnaya_sinkhronizatsiya_eschyo_ne),
                )
            }
            item {
                Text(
                    texts.getString(
                        R.string.local_data_summary,
                        stockCount,
                        russianPlural(
                            stockCount,
                            texts.getString(R.string.stock_batch_one),
                            texts.getString(R.string.stock_batch_few),
                            texts.getString(R.string.stock_batch_many),
                        ),
                        recipeCount,
                        russianPlural(
                            recipeCount,
                            texts.getString(R.string.saved_recipe_one),
                            texts.getString(R.string.saved_recipe_few),
                            texts.getString(R.string.saved_recipe_many),
                        ),
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            item {
                Text(
                    if (signedIn) {
                        texts.getString(R.string.vkhod_vypolnen_dannye_v)
                    } else {
                        texts.getString(R.string.vkhod_v_akkaunt_potrebuetsya) +
                            texts.getString(R.string.seychas_produkty_i_retsepty)
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}
