package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult

/** Общая валидация входа, регистрации и восстановления; тестируется без Android. */
class ValidateAuthUseCase {
    fun email(raw: String): DomainResult<String> {
        val normalized = raw.trim()
        if (normalized.length !in 5..254 ||
            !Regex("""^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$""").matches(normalized) ||
            normalized.contains("..")
        ) {
            return DomainResult.Failure(DomainError.InvalidInput("email", "Укажи корректный адрес электронной почты"))
        }
        return DomainResult.Success(normalized)
    }

    fun password(raw: String): DomainResult<String> =
        if (raw.length < 8 || raw.length > 72) {
            DomainResult.Failure(DomainError.InvalidInput("password", "Пароль должен содержать от 8 до 72 символов"))
        } else {
            DomainResult.Success(raw)
        }

    fun name(raw: String): DomainResult<String> {
        val normalized = raw.trim()
        return if (normalized.length !in 2..100) {
            DomainResult.Failure(DomainError.InvalidInput("name", "Имя должно содержать от 2 до 100 символов"))
        } else {
            DomainResult.Success(normalized)
        }
    }
}
