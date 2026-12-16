package com.example.freshcook.data.remote.auth

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.EmailAuthPurpose
import com.example.freshcook.domain.model.VerifiedEmailCode
import com.example.freshcook.domain.repository.EmailAuthRepository
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

/** Does not read or overwrite the normal session or the shared access-token provider. */
class SupabaseEmailAuthRepository
    @Inject
    constructor(
        private val api: SupabaseAuthApi,
    ) : EmailAuthRepository {
        /** Verifies the email OTP for the specified authentication purpose. */
        override suspend fun verifyCode(
            email: String,
            code: String,
            purpose: EmailAuthPurpose,
        ): DomainResult<VerifiedEmailCode> =
            call(verifying = true) {
                val type = if (purpose == EmailAuthPurpose.RECOVERY) "recovery" else "email"
                val response = api.verifyEmailCode(VerifyEmailCodeDto(email, code, type))
                val user = response.user
                val token = response.accessToken
                val verifiedEmail = user?.email
                if (token.isNullOrBlank() || verifiedEmail.isNullOrBlank() ||
                    !verifiedEmail.equals(email, ignoreCase = true) || user?.emailConfirmedAt.isNullOrBlank()
                ) {
                    return@call DomainResult.Failure(DomainError.AuthenticationRequired)
                }
                DomainResult.Success(VerifiedEmailCode(purpose, verifiedEmail, token))
            }

        /** Changes the password with the verified recovery token rather than the active application session. */
        override suspend fun changePassword(
            accessToken: String,
            password: String,
        ): DomainResult<Unit> =
            call {
                api.changePassword("Bearer $accessToken", ChangePasswordDto(password))
                DomainResult.Success(Unit)
            }

        /** Requests a replacement signup confirmation email. */
        override suspend fun resendConfirmation(email: String): DomainResult<Unit> =
            call {
                api.resendConfirmation(ResendConfirmationDto(email, "signup"))
                DomainResult.Success(Unit)
            }

        private suspend fun <T> call(
            verifying: Boolean = false,
            block: suspend () -> DomainResult<T>,
        ): DomainResult<T> =
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: SocketTimeoutException) {
                DomainResult.Failure(DomainError.RequestTimeout)
            } catch (_: IOException) {
                DomainResult.Failure(DomainError.Offline)
            } catch (error: HttpException) {
                val status = error.code()
                error.response()?.errorBody()?.close()
                val failure =
                    when (status) {
                        401, 403 -> {
                            DomainError.AuthenticationRequired
                        }

                        429 -> {
                            DomainError.RateLimited
                        }

                        408, 504 -> {
                            DomainError.RequestTimeout
                        }

                        in 500..599 -> {
                            DomainError.ExternalFailure("Сервер временно недоступен. Повтори попытку.")
                        }

                        400, 422 -> {
                            if (verifying) {
                                DomainError.AuthenticationRequired
                            } else {
                                DomainError.ExternalFailure("Сервер не принял запрос. Проверь данные или запроси новое письмо.")
                            }
                        }

                        else -> {
                            DomainError.ExternalFailure("Не удалось выполнить запрос. Повтори попытку.")
                        }
                    }
                DomainResult.Failure(failure)
            } catch (_: Exception) {
                DomainResult.Failure(DomainError.ExternalFailure("Не удалось обработать ответ сервера"))
            }
    }
