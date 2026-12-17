package com.example.freshcook.presentation.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.freshcook.R

/**
 * Сохраняет оригинальный рисунок и цвет XML-иконок в светлой теме.
 * В тёмной теме перекрашивает только терракотовые иконки (#A44F3B)
 * в MaterialTheme.primary. Синие XML-иконки (#58718B) в тёмной теме
 * получают MaterialTheme.secondary (#AFC7DA), без изменения исходных ресурсов.
 * Выбор темы основан на MaterialTheme: работает и с переключателем в галерее.
 */
@Composable
internal fun freshCookIconTintForTheme(
    @DrawableRes iconRes: Int,
): Color {
    if (MaterialTheme.colorScheme.surface.luminance() >= 0.5f) return Color.Unspecified

    return when (iconRes) {
        R.drawable.ic_barcode,
        R.drawable.ic_bell,
        R.drawable.ic_check_large,
        R.drawable.ic_email,
        R.drawable.ic_lock,
        R.drawable.ic_mobile_phone,
        R.drawable.ic_pencil,
        R.drawable.ic_qr_code,
        R.drawable.ic_sync,
        R.drawable.ic_sync_big,
        R.drawable.ic_user,
        R.drawable.ic_user_big,
        -> MaterialTheme.colorScheme.secondary

        R.drawable.ic_arrow_back,
        R.drawable.ic_bag,
        R.drawable.ic_bottle_of_milk,
        R.drawable.ic_calendar,
        R.drawable.ic_camera,
        R.drawable.ic_carrot,
        R.drawable.ic_check,
        R.drawable.ic_cheese,
        R.drawable.ic_circle,
        R.drawable.ic_circle_large,
        R.drawable.ic_clock,
        R.drawable.ic_corner_bottom_left,
        R.drawable.ic_email_large,
        R.drawable.ic_exclamation,
        R.drawable.ic_fridge,
        R.drawable.ic_lock_large,
        R.drawable.ic_meat,
        R.drawable.ic_milk,
        R.drawable.ic_moon,
        R.drawable.ic_plus,
        R.drawable.ic_plus_large,
        R.drawable.ic_qr_code_large,
        R.drawable.ic_recipe,
        R.drawable.ic_recipe_large,
        R.drawable.ic_sun,
        R.drawable.ic_wheat,
        R.drawable.ic_wifi,
        R.drawable.ic_yogurt,
        -> MaterialTheme.colorScheme.primary

        else -> Color.Unspecified
    }
}
