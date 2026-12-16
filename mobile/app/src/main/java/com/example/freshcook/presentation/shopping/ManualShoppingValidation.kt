package com.example.freshcook.presentation.shopping

/** Ошибки полей показываются рядом с вводом и не зависят от состояния сетевого слоя. */
internal data class ManualShoppingValidation(
    val nameError: String? = null,
    val amountError: String? = null,
) {
    val isValid: Boolean get() = nameError == null && amountError == null
}

/** Validates the name and quantity of a manual shopping entry. */
internal fun validateManualShoppingInput(
    name: String,
    rawAmount: String,
): ManualShoppingValidation {
    val nameError = if (name.isBlank()) "Укажи название продукта" else null
    val normalized = rawAmount.trim().replace(',', '.')
    val quantity = normalized.toBigDecimalOrNull()
    val amountError =
        when {
            normalized.isEmpty() -> "Укажи количество"
            quantity == null -> "Введи число, например 2 или 1,5"
            quantity.signum() <= 0 -> "Количество должно быть больше нуля"
            else -> null
        }
    return ManualShoppingValidation(nameError, amountError)
}
