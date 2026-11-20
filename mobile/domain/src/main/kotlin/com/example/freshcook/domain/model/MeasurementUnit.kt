package com.example.freshcook.domain.model

import java.math.BigDecimal

/** Конвертация допустима только внутри одной размерности. */
enum class UnitFamily { MASS, VOLUME, COUNT, UNRESOLVED }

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

    fun toBase(amount: BigDecimal): BigDecimal = amount.multiply(toBaseFactor)

    companion object {
        fun baseOf(family: UnitFamily): MeasurementUnit? =
            when (family) {
                UnitFamily.MASS -> GRAM
                UnitFamily.VOLUME -> MILLILITER
                UnitFamily.COUNT -> PIECE
                UnitFamily.UNRESOLVED -> null
            }
    }
}
