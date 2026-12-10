package com.example.freshcook.domain.common

/** Ошибки, понятные Presentation без Android-исключений или HTTP-кодов. */
sealed class DomainError {
    data class InvalidInput(
        val field: String,
        val reason: String,
    ) : DomainError()

    data class NotFound(
        val entity: String,
        val id: String,
    ) : DomainError()

    data class ClarificationRequired(
        val ingredient: String,
        val reason: String,
    ) : DomainError()

    data object Offline : DomainError()

    data object RequestTimeout : DomainError()

    data object AuthenticationRequired : DomainError()

    data object EmailNotConfirmed : DomainError()

    data object RateLimited : DomainError()

    data class ExternalFailure(
        val reason: String,
    ) : DomainError()

    data class StorageFailure(
        val reason: String,
    ) : DomainError()

    data class Conflict(
        val reason: String,
    ) : DomainError()

    data object CameraPermissionDenied : DomainError()

    data object ScanCancelled : DomainError()

    data object ScanUnreadable : DomainError()
}

/** Типизированный результат операции, удобный для обработки ошибок во ViewModel. */
sealed class DomainResult<out T> {
    data class Success<T>(
        val value: T,
    ) : DomainResult<T>()

    data class Failure(
        val error: DomainError,
    ) : DomainResult<Nothing>()
}

inline fun <T, R> DomainResult<T>.map(transform: (T) -> R): DomainResult<R> =
    when (this) {
        is DomainResult.Success -> DomainResult.Success(transform(value))
        is DomainResult.Failure -> this
    }
