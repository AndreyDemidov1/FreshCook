package com.example.freshcook.data.remote.error

import com.example.freshcook.domain.common.DomainError

/** Транспортные ошибки принадлежат Data, не просачиваются в Domain или UI. */
sealed interface NetworkFailure {
    data class Http(
        val status: Int,
        val code: String? = null,
        val detail: String? = null,
    ) : NetworkFailure

    data object Offline : NetworkFailure

    data object Timeout : NetworkFailure

    data object MalformedResponse : NetworkFailure

    data object ConnectionFailed : NetworkFailure

    fun toDomainError(): DomainError =
        when (this) {
            Offline -> {
                DomainError.Offline
            }

            Timeout -> {
                DomainError.RequestTimeout
            }

            MalformedResponse -> {
                DomainError.ExternalFailure("Некорректный ответ сервера")
            }

            ConnectionFailed -> {
                DomainError.ExternalFailure("Не удалось связаться с сервером")
            }

            is Http -> {
                when (status) {
                    400, 422 -> DomainError.InvalidInput("request", "Некорректный запрос")
                    401, 403 -> DomainError.AuthenticationRequired
                    404 -> DomainError.NotFound("remote", "")
                    408, 504 -> DomainError.RequestTimeout
                    409 -> DomainError.Conflict("Конфликт данных на сервере")
                    429 -> DomainError.RateLimited
                    in 500..599 -> DomainError.ExternalFailure("Сервер временно недоступен")
                    else -> DomainError.ExternalFailure("Ошибка сервера: $status")
                }
            }
        }
}
