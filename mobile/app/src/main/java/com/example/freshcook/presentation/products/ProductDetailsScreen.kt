package com.example.freshcook.presentation.products

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.domain.model.BuiltInProductCategories
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.common.unitLabel
import com.example.freshcook.presentation.ui.components.FreshCookCatalogImage
import com.example.freshcook.presentation.ui.components.FreshCookDetailImageScale
import com.example.freshcook.presentation.ui.components.FreshCookDialog
import com.example.freshcook.presentation.ui.components.FreshCookScreenState
import com.example.freshcook.presentation.ui.components.FreshCookStatePanel
import com.example.freshcook.presentation.ui.components.FreshCookTab
import java.time.format.DateTimeFormatter

/** Renders the product details screen from the supplied state and event callbacks. */
@Composable
fun ProductDetailsScreen(
    state: ProductDetailsUiState,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onProfileClick: () -> Unit,
    onTabSelected: (FreshCookTab) -> Unit,
    snackbarHost: @Composable () -> Unit,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {},
    deleting: Boolean = false,
) {
    val texts = LocalResources.current
    var showDeleteConfirmation by rememberSaveable { mutableStateOf(false) }
    if (showDeleteConfirmation) {
        FreshCookDialog(
            title = texts.getString(R.string.udalit_produkt_iz_zapasov),
            confirmText = texts.getString(R.string.delete),
            onDismiss = { showDeleteConfirmation = false },
            onConfirm = {
                showDeleteConfirmation = false
                onDelete()
            },
        ) {
            Text(texts.getString(R.string.eta_partiya_budet_udalena))
        }
    }
    FreshCookScreenFrame(
        title = texts.getString(R.string.detali_produkta),
        subtitle = texts.getString(R.string.svedeniya_o_lokalnykh_zapasakh),
        darkTheme = darkTheme,
        onThemeChange = onThemeChange,
        onBack = onBack,
        onProfileClick = onProfileClick,
        selectedTab = FreshCookTab.PRODUCTS,
        onTabSelected = onTabSelected,
        snackbarHost = snackbarHost,
        content = {
            when (state) {
                ProductDetailsUiState.Loading -> {
                    item {
                        FreshCookStatePanel(FreshCookScreenState.LOADING, title = texts.getString(R.string.zagruzhaem_produkt))
                    }
                }

                ProductDetailsUiState.NotFound -> {
                    item {
                        FreshCookStatePanel(FreshCookScreenState.EMPTY, title = texts.getString(R.string.produkt_ne_nayden))
                    }
                }

                ProductDetailsUiState.Error -> {
                    item {
                        FreshCookStatePanel(FreshCookScreenState.ERROR, title = texts.getString(R.string.ne_udalos_prochitat_produkt))
                    }
                }

                is ProductDetailsUiState.Content -> {
                    val entry = state.entry
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(onClick = onEdit) {
                                    Icon(
                                        painterResource(R.drawable.ic_pencil),
                                        contentDescription = texts.getString(R.string.edit_product),
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                IconButton(onClick = { showDeleteConfirmation = true }, enabled = !deleting) {
                                    Icon(
                                        painterResource(R.drawable.ic_trash),
                                        contentDescription = texts.getString(R.string.delete_product),
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                            FreshCookCatalogImage(
                                imageUrl = entry.product.customImageUri ?: entry.product.imageUrl,
                                contentDescription = entry.product.name,
                                modifier = Modifier.fillMaxWidth().height(200.dp),
                                contentScale = FreshCookDetailImageScale,
                                imagePadding = 8.dp,
                                placeholderTint = MaterialTheme.colorScheme.primary,
                                allowFullscreen = true,
                            )
                        }
                    }
                    item {
                        Text(
                            entry.product.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    item {
                        DetailField(texts.getString(R.string.category), BuiltInProductCategories.nameOf(entry.product.categoryId))
                    }
                    item {
                        val amount =
                            entry.batch.quantity
                                .stripTrailingZeros()
                                .toPlainString()
                        DetailField(texts.getString(R.string.ostatok), "$amount ${entry.batch.unit.unitLabel()}")
                    }
                    item {
                        val storage =
                            when (entry.batch.storageZoneId.lowercase()) {
                                "fridge" -> "Холодильник"
                                "freezer" -> "Морозилка"
                                "pantry" -> "Кладовая"
                                else -> entry.batch.storageZoneId
                            }
                        DetailField(texts.getString(R.string.storage_place), storage)
                    }
                    item {
                        val expiry =
                            entry.batch.expiryDate
                                ?.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                                ?: texts.getString(R.string.ne_ukazan)
                        DetailField(texts.getString(R.string.expiry_date), expiry)
                    }
                    val gtin = entry.product.gtin

                    if (!gtin.isNullOrBlank()) {
                        item {
                            DetailField(texts.getString(R.string.shtrikhkod_2), gtin)
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun DetailField(
    title: String,
    value: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
