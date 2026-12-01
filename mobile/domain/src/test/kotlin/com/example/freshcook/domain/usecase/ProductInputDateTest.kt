package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MeasurementUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ProductInputDateTest {
    private val validator = ValidateProductInputUseCase()

    @Test
    fun dateIsIgnoredWhenUserConfirmsUnknownExpiry() {
        val result = validator("tomato", "2", MeasurementUnit.PIECE, "fridge", "30.12.2026", "", true)
        assertTrue(result is DomainResult.Success)
        assertNull((result as DomainResult.Success).value.expiryDate)
    }

    @Test
    fun unrealisticYearIsRejected() {
        val result = validator("tomato", "2", MeasurementUnit.PIECE, "fridge", "11.12.1212")
        assertTrue(result is DomainResult.Failure)
        assertEquals("expiry", ((result as DomainResult.Failure).error as DomainError.InvalidInput).field)
    }

    @Test
    fun futureYearOutsideRangeIsRejected() {
        val result = validator("tomato", "2", MeasurementUnit.PIECE, "fridge", "11.12.2200")
        assertTrue(result is DomainResult.Failure)
    }

    @Test
    fun dateIsSavedWhenCheckboxIsNotSelected() {
        val result = validator("tomato", "2", MeasurementUnit.PIECE, "fridge", "30.12.2026", "", false)
        assertTrue(result is DomainResult.Success)
        assertEquals(LocalDate.of(2026, 12, 30), (result as DomainResult.Success).value.expiryDate)
    }
}
