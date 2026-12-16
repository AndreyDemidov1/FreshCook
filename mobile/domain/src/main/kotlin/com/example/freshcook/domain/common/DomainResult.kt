package com.example.freshcook.domain.common

/** Ошибки, понятные Presentation без Android-исключений или HTTP-кодов. */
sealed class DomainError {
    /** Describes input that failed domain validation. */
    data class InvalidInput(
        val field: String,
        val reason: String,
    ) : DomainError()

    /** Represents an entity that could not be found. */
    data class NotFound(
        val entity: String,
        val id: String,
    ) : DomainError()

    /** Indicates that additional ingredient information is needed. */
    data class ClarificationRequired(
        val ingredient: String,
        val reason: String,
    ) : DomainError()

    /** Indicates that the network is unavailable. */
    data object Offline : DomainError()

    /** Indicates that the request exceeded its time limit. */
    data object RequestTimeout : DomainError()

    /** Indicates that an authenticated session is required. */
    data object AuthenticationRequired : DomainError()

    /** Indicates that the account email must be confirmed before sign-in. */
    data object EmailNotConfirmed : DomainError()

    /** Indicates that the remote service rejected a request due to rate limiting. */
    data object RateLimited : DomainError()

    /** Describes a failure from an external service. */
    data class ExternalFailure(
        val reason: String,
    ) : DomainError()

    /** Describes a failure during persistent storage access. */
    data class StorageFailure(
        val reason: String,
    ) : DomainError()

    /** Describes a domain operation conflicting with existing data. */
    data class Conflict(
        val reason: String,
    ) : DomainError()

    /** Indicates that camera permission was denied. */
    data object CameraPermissionDenied : DomainError()

    /** Indicates that barcode scanning was cancelled. */
    data object ScanCancelled : DomainError()

    /** Indicates that the scanner could not read a barcode. */
    data object ScanUnreadable : DomainError()
}

/** Типизированный результат операции, удобный для обработки ошибок во ViewModel. */
sealed class DomainResult<out T> {
    /** Contains the successful result of a domain operation. */
    data class Success<T>(
        val value: T,
    ) : DomainResult<T>()

    /** Contains the domain error for a failed operation. */
    data class Failure(
        val error: DomainError,
    ) : DomainResult<Nothing>()
}

/** Transforms a successful result while preserving an existing domain failure. */
inline fun <T, R> DomainResult<T>.map(transform: (T) -> R): DomainResult<R> =
    when (this) {
        is DomainResult.Success -> DomainResult.Success(transform(value))
        is DomainResult.Failure -> this
    }
