package com.example.freshcook.presentation.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.freshcook.R

enum class FreshCookScreenState(
    val title: String,
    val description: String,
    @DrawableRes val iconRes: Int,
) {
    EMPTY("Добавь первый продукт", "Начни с ручного ввода или сканирования", R.drawable.ic_plus_large),
    LOADING("Подбираем рецепты", "Проверяем доступные ингредиенты", R.drawable.ic_recipe_large),
    OFFLINE("Нет соединения", "Локальные данные сохранены", R.drawable.ic_wifi),
    ERROR("Ошибка сервера", "Проверь соединение и повтори запрос", R.drawable.ic_exclamation),
    NO_CAMERA("Камера недоступна", "Разреши доступ или введи вручную", R.drawable.ic_camera),
}

/** Содержимое карточек пустых состояний, ошибок и загрузки из макетов. */
@Composable
fun FreshCookStatePanel(
    state: FreshCookScreenState,
    modifier: Modifier = Modifier,
    title: String = state.title,
    description: String = state.description,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 328.dp)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                modifier = Modifier.size(132.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(state.iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(58.dp),
                        tint = freshCookIconTintForTheme(state.iconRes),
                    )
                    if (state == FreshCookScreenState.LOADING) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(92.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 3.dp,
                        )
                    }
                }
            }
            Text(
                text = title,
                modifier = Modifier.padding(top = 22.dp),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = description,
                modifier = Modifier.padding(top = 12.dp).heightIn(min = 40.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
