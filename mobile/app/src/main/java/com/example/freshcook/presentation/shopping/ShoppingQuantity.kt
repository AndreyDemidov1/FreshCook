package com.example.freshcook.presentation.shopping

import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.ShoppingItem
import com.example.freshcook.domain.model.ShoppingSource
import com.example.freshcook.presentation.common.unitLabel
import java.math.BigDecimal

/** Formats the shopping item quantity and unit for display. */
internal fun formatShoppingQuantity(item: ShoppingItem): String {
    val displayUnit =
        if (item.source == ShoppingSource.GENERATED && item.quantity >= BigDecimal(1000)) {
            when (item.unit) {
                MeasurementUnit.GRAM -> MeasurementUnit.KILOGRAM
                MeasurementUnit.MILLILITER -> MeasurementUnit.LITER
                else -> item.unit
            }
        } else {
            item.unit
        }
    val quantity = if (displayUnit == item.unit) item.quantity else item.quantity.movePointLeft(3)
    return "${quantity.stripTrailingZeros().toPlainString().replace('.', ',')} ${displayUnit.unitLabel()}"
}
