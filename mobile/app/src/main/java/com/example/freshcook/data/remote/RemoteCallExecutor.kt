package com.example.freshcook.data.remote

import com.example.freshcook.data.remote.error.NetworkErrorHandler
import com.example.freshcook.domain.common.DomainResult
import kotlinx.coroutines.CancellationException
import retrofit2.Response

/** Одна точка обработки ошибок для всех методов сервера. */
class RemoteCallExecutor(
    private val networkStatus: NetworkStatus,
    private val errors: NetworkErrorHandler,
) {
    /** Executes a remote request and maps the response or failure to a domain result. */
    suspend fun <T : Any, R> execute(
        request: suspend () -> Response<T>,
        convert: (T) -> R,
    ): DomainResult<R> {
        if (!networkStatus.hasNetwork()) {
            return DomainResult.Failure(com.example.freshcook.domain.common.DomainError.Offline)
        }
        return try {
            val response = request()
            if (!response.isSuccessful) {
                DomainResult.Failure(errors.fromHttp(response.code(), response.errorBody()).toDomainError())
            } else {
                val body = response.body()
                if (body == null) {
                    DomainResult.Failure(
                        com.example.freshcook.domain.common.DomainError
                            .ExternalFailure("Пустой ответ сервера"),
                    )
                } else {
                    DomainResult.Success(convert(body))
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled // нельзя превращать отмену корутины в ошибку сети
        } catch (t: Exception) {
            DomainResult.Failure(errors.fromThrowable(t).toDomainError())
        }
    }
}
