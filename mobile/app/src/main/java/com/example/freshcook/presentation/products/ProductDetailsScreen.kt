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
    var showDeleteConfirmation by rememberSaveable { mutableStateOf(false) }
    if (showDeleteConfirmation) {
        FreshCookDialog(
            title = "Удалить продукт из запасов?",
            confirmText = "Удалить",
            onDismiss = { showDeleteConfirmation = false },
            onConfirm = {
                showDeleteConfirmation = false
                onDelete()
            },
        ) {
            Text("Эта партия будет удалена с устройства. Другие партии этого товара сохранятся.")
        }
    }
    FreshCookScreenFrame(
        title = "Детали продукта",
        subtitle = "Сведения о локальных запасах",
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
                        FreshCookStatePanel(FreshCookScreenState.LOADING, title = "Загружаем продукт")
                    }
                }

                ProductDetailsUiState.NotFound -> {
                    item {
                        FreshCookStatePanel(FreshCookScreenState.EMPTY, title = "Продукт не найден")
                    }
                }

                ProductDetailsUiState.Error -> {
                    item {
                        FreshCookStatePanel(FreshCookScreenState.ERROR, title = "Не удалось прочитать продукт")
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
                                        contentDescription = "Редактировать продукт",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                IconButton(onClick = { showDeleteConfirmation = true }, enabled = !deleting) {
                                    Icon(
                                        painterResource(R.drawable.ic_trash),
                                        contentDescription = "Удалить продукт",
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
                        DetailField("Категория", BuiltInProductCategories.nameOf(entry.product.categoryId))
                    }
                    item {
                        val amount =
                            entry.batch.quantity
                                .stripTrailingZeros()
                                .toPlainString()
                        DetailField("Остаток", "$amount ${entry.batch.unit.unitLabel()}")
                    }
                    item {
                        val storage =
                            when (entry.batch.storageZoneId.lowercase()) {
                                "fridge" -> "Холодильник"
                                "freezer" -> "Морозилка"
                                "pantry" -> "Кладовая"
                                else -> entry.batch.storageZoneId
                            }
                        DetailField("Место хранения", storage)
                    }
                    item {
                        val expiry =
                            entry.batch.expiryDate
                                ?.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                                ?: "Не указан"
                        DetailField("Срок годности", expiry)
                    }
                    val gtin = entry.product.gtin

                    if (!gtin.isNullOrBlank()) {
                        item {
                            DetailField("Штрихкод", gtin)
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
