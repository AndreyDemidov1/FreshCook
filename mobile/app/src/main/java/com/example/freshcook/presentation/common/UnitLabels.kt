package com.example.freshcook.presentation.common

import com.example.freshcook.domain.model.MeasurementUnit

/** Returns the display label for the measurement unit. */
fun MeasurementUnit.unitLabel(): String =
    when (this) {
        MeasurementUnit.GRAM -> "г"
        MeasurementUnit.KILOGRAM -> "кг"
        MeasurementUnit.MILLILITER -> "мл"
        MeasurementUnit.LITER -> "л"
        MeasurementUnit.PIECE -> "шт"
        MeasurementUnit.CUP -> "чаш."
        MeasurementUnit.TABLESPOON -> "ст. л."
        MeasurementUnit.TEASPOON -> "ч. л."
        MeasurementUnit.TO_TASTE -> "по вкусу"
        MeasurementUnit.UNKNOWN -> "ед."
    }
