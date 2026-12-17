package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult

/** Общая валидация входа, регистрации и восстановления; тестируется без Android. */
class ValidateAuthUseCase {
    private val emailPattern = Regex("""^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$""")

    /** Validates the trimmed email address and returns the normalized value or a field-specific error. */
    fun email(raw: String): DomainResult<String> {
        val normalized = raw.trim()
        if (normalized.length !in 5..254 ||
            !emailPattern.matches(normalized) ||
            normalized.contains("..")
        ) {
            return DomainResult.Failure(DomainError.InvalidInput("email", "Укажи корректный адрес электронной почты"))
        }
        return DomainResult.Success(normalized)
    }

    /** Accepts passwords of 8 to 72 characters without trimming or changing their contents. */
    fun password(raw: String): DomainResult<String> =
        if (raw.length < 8 || raw.length > 72) {
            DomainResult.Failure(DomainError.InvalidInput("password", "Пароль должен содержать от 8 до 72 символов"))
        } else {
            DomainResult.Success(raw)
        }

    /** Trims the display name and checks that its length is between 2 and 100 characters. */
    fun name(raw: String): DomainResult<String> {
        val normalized = raw.trim()
        return if (normalized.length !in 2..100) {
            DomainResult.Failure(DomainError.InvalidInput("name", "Имя должно содержать от 2 до 100 символов"))
        } else {
            DomainResult.Success(normalized)
        }
    }
}
