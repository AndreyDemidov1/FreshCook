package com.example.freshcook.presentation.calendar

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.common.unitLabel
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookTab
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CalendarScreen(
    entries: List<StockEntry>,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onProfileClick: () -> Unit,
    onTabSelected: (FreshCookTab) -> Unit,
    onPlanClick: () -> Unit,
    snackbarHost: @Composable () -> Unit,
) {
    var monthText by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    var selectedText by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    val month = YearMonth.parse(monthText)
    val selected = LocalDate.parse(selectedText)
    val withDates = entries.filter { it.batch.expiryDate != null && it.batch.quantity.signum() > 0 }
    val dates = withDates.mapNotNull { it.batch.expiryDate }.toSet()
    val formatter = DateTimeFormatter.ofPattern("LLLL yyyy", Locale.forLanguageTag("ru"))
    FreshCookScreenFrame(
        "Сроки годности",
        "Ничего не забудется",
        darkTheme,
        onThemeChange,
        null,
        selectedTab = FreshCookTab.CALENDAR,
        onTabSelected = onTabSelected,
        onProfileClick = onProfileClick,
        snackbarHost = snackbarHost,
        content = {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = { monthText = month.minusMonths(1).toString() }) {
                        Icon(painterResource(R.drawable.ic_chevron_left), "Предыдущий месяц")
                    }
                    Text(
                        month.format(formatter).replaceFirstChar { it.titlecase(Locale.forLanguageTag("ru")) },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    IconButton(onClick = { monthText = month.plusMonths(1).toString() }) {
                        Icon(
                            painterResource(R.drawable.ic_chevron_left),
                            "Следующий месяц",
                            modifier = Modifier.size(24.dp).rotate(180f),
                        )
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row {
                        listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEach { day ->
                            androidx.compose.foundation.layout.Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                Text(
                                    day,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    val offset = month.atDay(1).dayOfWeek.value - 1
                    val count = month.lengthOfMonth()
                    repeat((offset + count + 6) / 7) { week ->
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(7) { weekday ->
                                val number = week * 7 + weekday - offset + 1
                                val date = if (number in 1..count) month.atDay(number) else null
                                val highlighted = date != null && date in dates
                                val active = date == selected
                                val dateBackground by animateColorAsState(
                                    targetValue =
                                        when {
                                            active -> MaterialTheme.colorScheme.primary
                                            highlighted -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                            else -> MaterialTheme.colorScheme.background
                                        },
                                    label = "calendar-day-background",
                                )
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = CircleShape,
                                    color = dateBackground,
                                    onClick = { if (date != null) selectedText = date.toString() },
                                    enabled = date != null,
                                ) {
                                    androidx.compose.foundation.layout.Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            if (date == null) "" else number.toString(),
                                            color =
                                                when {
                                                    active -> MaterialTheme.colorScheme.onPrimary
                                                    highlighted -> MaterialTheme.colorScheme.primary
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                },
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item {
                Text(
                    "Продукты на ${selected.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            val onDay = withDates.filter { it.batch.expiryDate == selected }
            if (onDay.isEmpty()) {
                item { Text("На выбранную дату сроков годности нет", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
                onDay.forEach { entry ->
                    item(key = entry.batch.id) { CalendarEntryRow(entry) }
                }
            }
            item { FreshCookButton("План приготовления", onPlanClick, Modifier.fillMaxWidth()) }
            item {
                Text(
                    "Всего партий со сроком годности: ${withDates.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

@Composable
private fun CalendarEntryRow(entry: StockEntry) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(entry.product.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(
                "${entry.batch.quantity.stripTrailingZeros().toPlainString()} ${entry.batch.unit.unitLabel()}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
