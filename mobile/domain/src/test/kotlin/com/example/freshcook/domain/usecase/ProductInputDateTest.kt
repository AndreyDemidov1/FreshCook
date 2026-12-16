package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MeasurementUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Regression tests for product input date. */
class ProductInputDateTest {
    private val validator = ValidateProductInputUseCase()

    /** Test case: date is ignored when user confirms unknown expiry. */
    @Test
    fun dateIsIgnoredWhenUserConfirmsUnknownExpiry() {
        val result = validator("tomato", "2", MeasurementUnit.PIECE, "fridge", "30.12.2026", "", true)
        assertTrue(result is DomainResult.Success)
        assertNull((result as DomainResult.Success).value.expiryDate)
    }

    /** Test case: unrealistic year is rejected. */
    @Test
    fun unrealisticYearIsRejected() {
        val result = validator("tomato", "2", MeasurementUnit.PIECE, "fridge", "11.12.1212")
        assertTrue(result is DomainResult.Failure)
        assertEquals("expiry", ((result as DomainResult.Failure).error as DomainError.InvalidInput).field)
    }

    /** Test case: future year outside range is rejected. */
    @Test
    fun futureYearOutsideRangeIsRejected() {
        val result = validator("tomato", "2", MeasurementUnit.PIECE, "fridge", "11.12.2200")
        assertTrue(result is DomainResult.Failure)
    }

    /** Test case: date is saved when checkbox is not selected. */
    @Test
    fun dateIsSavedWhenCheckboxIsNotSelected() {
        val result = validator("tomato", "2", MeasurementUnit.PIECE, "fridge", "30.12.2026", "", false)
        assertTrue(result is DomainResult.Success)
        assertEquals(LocalDate.of(2026, 12, 30), (result as DomainResult.Success).value.expiryDate)
    }

    /** Both supported date formats produce the same result, including after a rejected date. */
    @Test
    fun dateFormatsRemainEquivalentAcrossRepeatedValidation() {
        val invalid = validator("tomato", "2", MeasurementUnit.PIECE, "fridge", "29.02.2025")
        assertTrue(invalid is DomainResult.Failure)
        val dotted = validator("tomato", "2", MeasurementUnit.PIECE, "fridge", "29.02.2028")
        val iso = validator("tomato", "2", MeasurementUnit.PIECE, "fridge", "2028-02-29")
        assertTrue(dotted is DomainResult.Success)
        assertEquals(dotted, iso)
    }
}
