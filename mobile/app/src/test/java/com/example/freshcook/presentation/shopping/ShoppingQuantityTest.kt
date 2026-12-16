package com.example.freshcook.presentation.shopping

import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.ShoppingItem
import com.example.freshcook.domain.model.ShoppingSource
import org.junit.Assert.assertEquals
import org.junit.Test

/** Regression tests for shopping quantity. */
class ShoppingQuantityTest {
    /** Test case: generated amounts use readable units. */
    @Test
    fun generatedAmountsUseReadableUnits() {
        assertEquals("500 г", formatShoppingQuantity(item("500", MeasurementUnit.GRAM)))
        assertEquals("1 кг", formatShoppingQuantity(item("1000", MeasurementUnit.GRAM)))
        assertEquals("1,2 кг", formatShoppingQuantity(item("1200", MeasurementUnit.GRAM)))
        assertEquals("750 мл", formatShoppingQuantity(item("750", MeasurementUnit.MILLILITER)))
        assertEquals("1,5 л", formatShoppingQuantity(item("1500", MeasurementUnit.MILLILITER)))
        assertEquals("1000 шт", formatShoppingQuantity(item("1000", MeasurementUnit.PIECE)))
    }

    /** Test case: manual amounts keep selected units. */
    @Test
    fun manualAmountsKeepSelectedUnits() {
        assertEquals("1000 г", formatShoppingQuantity(item("1000", MeasurementUnit.GRAM, ShoppingSource.MANUAL)))
        assertEquals("1000 мл", formatShoppingQuantity(item("1000", MeasurementUnit.MILLILITER, ShoppingSource.MANUAL)))
    }

    private fun item(
        quantity: String,
        unit: MeasurementUnit,
        source: ShoppingSource = ShoppingSource.GENERATED,
    ) = ShoppingItem("id", "Продукт", quantity.toBigDecimal(), unit, source)
}
