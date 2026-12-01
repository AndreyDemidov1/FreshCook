package com.example.freshcook.domain.common

/** Причина некорректного GTIN; пустой код допустим только в необязательном поле. */
fun gtinValidationError(code: String): String? =
    when {
        code.any { it !in '0'..'9' } -> "Штрихкод должен содержать только цифры"
        code.length !in setOf(8, 12, 13, 14) -> "Штрихкод должен содержать 8, 12, 13 или 14 цифр"
        !isValidGtin(code) -> "Неверная контрольная цифра GTIN"
        else -> null
    }

/** Проверка контрольной цифры GTIN-8/12/13/14. */
fun isValidGtin(code: String): Boolean {
    if (code.length !in setOf(8, 12, 13, 14) || code.any { it !in '0'..'9' }) return false

    val checksumSum =
        code
            .dropLast(1)
            .reversed()
            .mapIndexed { index, char ->
                (char - '0') * if (index % 2 == 0) 3 else 1
            }.sum()
    val checkDigit = (10 - checksumSum % 10) % 10
    return checkDigit == code.last() - '0'
}
