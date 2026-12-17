package com.example.freshcook.domain.model

import java.math.BigDecimal

/** Конвертация допустима только внутри одной размерности. */
enum class UnitFamily { MASS, VOLUME, COUNT, UNRESOLVED }

/** Measurement unit with its dimension family and conversion factor to the base unit. */
enum class MeasurementUnit(
    val family: UnitFamily,
    val toBaseFactor: BigDecimal,
) {
    GRAM(UnitFamily.MASS, BigDecimal.ONE),
    KILOGRAM(UnitFamily.MASS, BigDecimal("1000")),
    MILLILITER(UnitFamily.VOLUME, BigDecimal.ONE),
    LITER(UnitFamily.VOLUME, BigDecimal("1000")),
    PIECE(UnitFamily.COUNT, BigDecimal.ONE),
    CUP(UnitFamily.UNRESOLVED, BigDecimal.ONE),
    TABLESPOON(UnitFamily.UNRESOLVED, BigDecimal.ONE),
    TEASPOON(UnitFamily.UNRESOLVED, BigDecimal.ONE),
    TO_TASTE(UnitFamily.UNRESOLVED, BigDecimal.ONE),
    UNKNOWN(UnitFamily.UNRESOLVED, BigDecimal.ONE),
    ;

    /** Multiplies the amount by the conversion factor to its base unit. */
    fun toBase(amount: BigDecimal): BigDecimal = amount.multiply(toBaseFactor)

    /** Companion-level constants or factory operations for MeasurementUnit. */
    companion object {
        /** Returns the base unit for a supported dimension family, or null if unresolved. */
        fun baseOf(family: UnitFamily): MeasurementUnit? =
            when (family) {
                UnitFamily.MASS -> GRAM
                UnitFamily.VOLUME -> MILLILITER
                UnitFamily.COUNT -> PIECE
                UnitFamily.UNRESOLVED -> null
            }
    }
}
