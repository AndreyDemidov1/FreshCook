package com.example.freshcook.data.local.repository

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import kotlinx.coroutines.CancellationException

/** Ошибки сохранения не покидают Data и не маскируют отмену корутин. */
internal suspend fun <T> writeSafely(block: suspend () -> DomainResult<T>): DomainResult<T> =
    try {
        block()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        DomainResult.Failure(DomainError.StorageFailure(error.message ?: "Ошибка локального хранилища"))
    }
