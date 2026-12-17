package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.common.gtinValidationError
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.UnitFamily
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

/** Normalized product input returned after successful validation. */
data class ValidProductInput(
    val name: String,
    val quantity: BigDecimal,
    val unit: MeasurementUnit,
    val storageZoneId: String,
    val expiryDate: LocalDate?,
    val gtin: String?,
    val confirmedWithoutExpiry: Boolean,
)

/** Validates product fields before stock persistence. */
class ValidateProductInputUseCase {
    private val dottedDateFormatter = DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT)

    /** Validates and normalizes product input for stock operations. */
    operator fun invoke(
        name: String,
        quantity: String,
        unit: MeasurementUnit,
        storageZoneId: String,
        expiry: String,
        gtin: String = "",
        confirmedWithoutExpiry: Boolean = false,
    ): DomainResult<ValidProductInput> {
        val productName = name.trim()
        if (productName.length !in 1..200) {
            return DomainResult.Failure(DomainError.InvalidInput("name", "Укажи название продукта (до 200 символов)"))
        }
        val amount = quantity.trim().replace(',', '.').toBigDecimalOrNull()
        if (amount == null || amount.signum() <= 0 || amount.scale() > 3 || amount.precision() > 12) {
            return DomainResult.Failure(DomainError.InvalidInput("quantity", "Введи положительное количество, например 1,5"))
        }
        if (unit.family == UnitFamily.UNRESOLVED) {
            return DomainResult.Failure(DomainError.InvalidInput("unit", "Выбери точную единицу измерения"))
        }
        if (storageZoneId !in setOf("fridge", "freezer", "pantry")) {
            return DomainResult.Failure(DomainError.InvalidInput("storage", "Выбери место хранения"))
        }
        // Если выбрано «срок неизвестен», введённую ранее дату не сохраняем,
        // но UI сохраняет её для восстановления после снятия флажка.
        val day =
            try {
                parseExpiry(expiry, confirmedWithoutExpiry)
            } catch (_: DateTimeParseException) {
                return DomainResult.Failure(DomainError.InvalidInput("expiry", "Дата: ДД.ММ.ГГГГ или ГГГГ-ММ-ДД"))
            }
        if (day == null && !confirmedWithoutExpiry) {
            return DomainResult.Failure(DomainError.InvalidInput("expiry", "Укажи срок годности или подтверди его отсутствие"))
        }
        if (day != null && day.year !in 2000..2100) {
            return DomainResult.Failure(DomainError.InvalidInput("expiry", "Проверь год: допустимо от 2000 до 2100"))
        }
        val code = gtin.trim().takeIf { it.isNotEmpty() }
        code?.let { gtinValidationError(it) }?.let { reason ->
            return DomainResult.Failure(DomainError.InvalidInput("gtin", reason))
        }
        return DomainResult.Success(
            ValidProductInput(productName, amount, unit, storageZoneId, day, code, confirmedWithoutExpiry),
        )
    }

    private fun parseExpiry(
        expiry: String,
        confirmedWithoutExpiry: Boolean,
    ): LocalDate? {
        if (confirmedWithoutExpiry) return null
        val text = expiry.trim().takeIf { it.isNotEmpty() } ?: return null
        return if ('.' in text) LocalDate.parse(text, dottedDateFormatter) else LocalDate.parse(text)
    }
}
