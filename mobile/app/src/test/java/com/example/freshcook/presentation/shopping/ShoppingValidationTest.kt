package com.example.freshcook.presentation.shopping

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingValidationTest {
    @Test
    fun emptyProductIsReported() {
        val result = validateManualShoppingInput("   ", "1")
        assertFalse(result.isValid)
        assertEquals("Укажи название продукта", result.nameError)
    }

    @Test
    fun lettersInsteadOfNumberAreReported() {
        val result = validateManualShoppingInput("Помидоры", "1fbfth")
        assertFalse(result.isValid)
        assertEquals("Введи число, например 2 или 1,5", result.amountError)
    }

    @Test
    fun emptyOrNonPositiveAmountIsReported() {
        assertEquals("Укажи количество", validateManualShoppingInput("Хлеб", " ").amountError)
        assertEquals("Количество должно быть больше нуля", validateManualShoppingInput("Хлеб", "0").amountError)
        assertEquals("Количество должно быть больше нуля", validateManualShoppingInput("Хлеб", "-2").amountError)
    }

    @Test
    fun validDecimalWithCommaOrDotIsAccepted() {
        assertTrue(validateManualShoppingInput("Яблоки", "1,5").isValid)
        assertTrue(validateManualShoppingInput("Яблоки", "2.5").isValid)
    }
}
