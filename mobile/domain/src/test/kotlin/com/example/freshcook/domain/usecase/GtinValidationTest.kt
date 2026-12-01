package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.gtinValidationError
import com.example.freshcook.domain.common.isValidGtin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GtinValidationTest {
    @Test
    fun ean13PassesCorrectChecksum() {
        assertTrue(isValidGtin("3017620422003"))
    }

    @Test
    fun ean8WithWrongChecksumIsRejected() {
        assertFalse(isValidGtin("12345678"))
        assertTrue(isValidGtin("12345670"))
    }

    @Test
    fun invalidLengthsAndLettersAreRejected() {
        assertFalse(isValidGtin("123456789"))
        assertFalse(isValidGtin("1234567A"))
        assertFalse(isValidGtin(""))
    }

    @Test
    fun invalidInputExplainsItsCause() {
        assertEquals("Штрихкод должен содержать 8, 12, 13 или 14 цифр", gtinValidationError("123132123"))
        assertEquals("Штрихкод должен содержать только цифры", gtinValidationError("1234567A"))
        assertEquals("Неверная контрольная цифра GTIN", gtinValidationError("12345678"))
        assertNull(gtinValidationError("3017620422003"))
    }

    @Test
    fun gtin14UsesSameChecksumRule() {
        assertTrue(isValidGtin("03017620422003"))
    }
}
