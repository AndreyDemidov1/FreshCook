package com.example.freshcook.data.remote.auth

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AuthUser
import com.example.freshcook.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject
import javax.inject.Singleton

/** Implements the domain authentication contract using Supabase and local session storage. */
@Singleton
class SupabaseAuthRepository
    @Inject
    constructor(
        private val api: SupabaseAuthApi,
        private val storage: SessionStore,
        private val tokenProvider: InMemoryAccessTokenProvider,
        private val json: Json,
    ) : AuthRepository {
        private val mutex = Mutex()
        private val mutableUser = MutableStateFlow<AuthUser?>(null)
        override val currentUser: StateFlow<AuthUser?> = mutableUser

        /** Attempts to restore the persisted authentication session. */
        override suspend fun restoreSession(): DomainResult<Unit> =
            mutex.withLock {
                val session = withContext(Dispatchers.IO) { storage.read() }
                if (session == null) {
                    tokenProvider.updateAccessToken(null)
                    mutableUser.value = null
                    return@withLock DomainResult.Success(Unit)
                }
                if (session.expiresAt > nowSeconds() + 60) {
                    publish(session)
                    return@withLock DomainResult.Success(Unit)
                }
                refreshStored(session)
            }

        /** Attempts to renew the current authentication session. */
        override suspend fun refreshSession(): DomainResult<Unit> =
            mutex.withLock {
                val session =
                    withContext(Dispatchers.IO) { storage.read() }
                        ?: return@withLock DomainResult.Failure(DomainError.AuthenticationRequired)
                refreshStored(session)
            }

        // The server rotates refresh tokens. Finish saving the response even if the caller's
        // screen is closed. The HTTP client already has a bounded call timeout.
        private suspend fun refreshStored(session: StoredSession): DomainResult<Unit> =
            withContext(NonCancellable) {
                try {
                    val response = api.refresh(refresh = RefreshDto(session.refreshToken))
                    remember(sessionFromResponse(response, session.user()))
                    DomainResult.Success(Unit)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: HttpException) {
                    val code = authErrorCode(error)
                    if (error.code() in 400..499 && code in revokedSessionCodes) {
                        clearSession()
                        DomainResult.Failure(DomainError.ExternalFailure("Сессия завершена. Войди в аккаунт снова"))
                    } else {
                        publish(session)
                        DomainResult.Failure(httpFailure(error.code(), code, refreshing = true))
                    }
                } catch (_: SocketTimeoutException) {
                    publish(session)
                    DomainResult.Failure(DomainError.RequestTimeout)
                } catch (_: IOException) {
                    publish(session)
                    DomainResult.Failure(DomainError.Offline)
                } catch (_: Exception) {
                    publish(session)
                    DomainResult.Failure(DomainError.ExternalFailure("Не удалось обновить сессию. Повтори попытку"))
                }
            }

        /** Authenticates using the supplied credentials. */
        override suspend fun signIn(
            email: String,
            password: String,
        ): DomainResult<AuthUser> =
            mutex.withLock {
                call {
                    val response = api.signIn(credentials = AuthCredentialsDto(email, password))
                    val updated = sessionFromResponse(response, null)
                    remember(updated)
                    updated.user()
                }
            }

        /** Creates an account using the supplied registration data. */
        override suspend fun register(
            name: String,
            email: String,
            password: String,
        ): DomainResult<AuthUser?> =
            mutex.withLock {
                call {
                    val response = api.signUp(SignupDto(email, password, mapOf("display_name" to name)))
                    if (response.accessToken.isNullOrBlank() || response.refreshToken.isNullOrBlank()) {
                        // Требуется подтверждение адреса, сессия ещё не создана.
                        null
                    } else {
                        val updated = sessionFromResponse(response, AuthUser(response.user?.id ?: "", email, name))
                        remember(updated)
                        updated.user()
                    }
                }
            }

        /** Requests a password recovery email for the supplied address. */
        override suspend fun requestPasswordReset(email: String): DomainResult<Unit> =
            call {
                api.recover(RecoverDto(email))
                Unit
            }

        /** Updates the authenticated user display name. */
        override suspend fun updateDisplayName(name: String): DomainResult<AuthUser> =
            mutex.withLock {
                val current =
                    withContext(Dispatchers.IO) { storage.read() }
                        ?: return@withLock DomainResult.Failure(DomainError.AuthenticationRequired)
                if (current.expiresAt <= nowSeconds() + 60) {
                    val refreshed = refreshStored(current)
                    if (refreshed is DomainResult.Failure) return@withLock refreshed
                }
                val active =
                    withContext(Dispatchers.IO) { storage.read() }
                        ?: return@withLock DomainResult.Failure(DomainError.AuthenticationRequired)
                call {
                    val remote = api.updateUser(UpdateAccountDto(mapOf("display_name" to name)))
                    // Поддерживаем профиль PostgreSQL в согласованном состоянии с auth.users.
                    api.updateProfileName("eq.${active.userId}", mapOf("display_name" to name))
                    val updated = active.copy(displayName = remote.metadata["display_name"]?.jsonPrimitive?.contentOrNull ?: name)
                    remember(updated)
                    updated.user()
                }
            }

        /** Requests deletion of the authenticated account. */
        override suspend fun deleteAccount(): DomainResult<Unit> =
            mutex.withLock {
                val session =
                    withContext(Dispatchers.IO) { storage.read() }
                        ?: return@withLock DomainResult.Failure(DomainError.AuthenticationRequired)
                if (session.expiresAt <= nowSeconds() + 60) {
                    val refreshed = refreshStored(session)
                    if (refreshed is DomainResult.Failure) return@withLock refreshed
                }
                when (
                    val result =
                        call {
                            api.deleteAccount()
                            Unit
                        }
                ) {
                    is DomainResult.Failure -> {
                        result
                    }

                    is DomainResult.Success -> {
                        clearSession()
                        DomainResult.Success(Unit)
                    }
                }
            }

        /** Signs out the authenticated user. */
        override suspend fun signOut(): DomainResult<Unit> =
            mutex.withLock {
                // Даже если сервер недоступен, локальная сессия должна быть очищена.
                try {
                    api.signOut()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    Unit
                }
                clearSession()
                DomainResult.Success(Unit)
            }

        private fun StoredSession.user() = AuthUser(userId, email, displayName)

        private suspend fun remember(session: StoredSession) {
            withContext(Dispatchers.IO) { storage.write(session) }
            publish(session)
        }

        // Keep the cached profile offline, but do not publish an already expired JWT.
        private fun publish(session: StoredSession) {
            tokenProvider.updateAccessToken(session.accessToken.takeIf { session.expiresAt > nowSeconds() })
            mutableUser.value = session.user()
        }

        private suspend fun clearSession() {
            withContext(Dispatchers.IO) { storage.clear() }
            tokenProvider.updateAccessToken(null)
            mutableUser.value = null
        }

        private fun nowSeconds(): Long = System.currentTimeMillis() / 1000

        private val revokedSessionCodes =
            setOf(
                "refresh_token_not_found",
                "refresh_token_already_used",
                "session_not_found",
                "session_expired",
                "user_not_found",
                "user_banned",
            )

        private fun authErrorCode(error: HttpException): String? =
            runCatching {
                val body =
                    error
                        .response()
                        ?.errorBody()
                        ?.use { it.string() }
                        .orEmpty()
                val parsed = json.parseToJsonElement(body).jsonObject
                (parsed["error_code"] ?: parsed["code"])
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?.takeIf { it.matches(Regex("[a-z][a-z0-9_]{0,63}")) }
            }.getOrNull()

        private fun httpFailure(
            status: Int,
            code: String?,
            refreshing: Boolean = false,
        ): DomainError {
            if (status == 429) return DomainError.RateLimited
            if (status == 408 || status == 504) return DomainError.RequestTimeout
            if (status in 500..599) return DomainError.ExternalFailure("Сервер временно недоступен. Повтори попытку позднее")
            if (!refreshing && status in 400..499 && code == "email_not_confirmed") return DomainError.EmailNotConfirmed
            val message =
                when {
                    code == "invalid_credentials" && !refreshing -> "Неверная почта или пароль"
                    refreshing -> "Не удалось обновить сессию. Повтори попытку"
                    status == 403 -> "Доступ запрещён"
                    status == 422 -> "Данные не приняты сервером. Проверь поля"
                    else -> "Ошибка авторизации"
                }
            val details = if (code == null) "$status" else "$status, $code"
            return DomainError.ExternalFailure("$message ($details)")
        }

        private fun sessionFromResponse(
            response: AuthResponseDto,
            fallback: AuthUser?,
        ): StoredSession {
            val access = requireNotNull(response.accessToken?.takeIf(String::isNotBlank)) { "Нет access token" }
            val refresh = requireNotNull(response.refreshToken?.takeIf(String::isNotBlank)) { "Нет refresh token" }
            val remote = response.user
            val id = remote?.id ?: response.id ?: fallback?.id.orEmpty()
            val email = remote?.email ?: response.email ?: fallback?.email.orEmpty()
            require(id.isNotBlank() && email.isNotBlank()) { "Некорректный ответ авторизации" }
            return StoredSession(
                access,
                refresh,
                nowSeconds() + response.expiresIn,
                id,
                email,
                remote
                    ?.metadata
                    ?.get("display_name")
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?: response.metadata["display_name"]?.jsonPrimitive?.contentOrNull
                    ?: fallback?.displayName.orEmpty(),
            )
        }

        private suspend fun <T> call(block: suspend () -> T): DomainResult<T> =
            try {
                DomainResult.Success(block())
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: SocketTimeoutException) {
                DomainResult.Failure(DomainError.RequestTimeout)
            } catch (_: IOException) {
                DomainResult.Failure(DomainError.Offline)
            } catch (error: HttpException) {
                DomainResult.Failure(httpFailure(error.code(), authErrorCode(error)))
            } catch (_: Exception) {
                DomainResult.Failure(DomainError.ExternalFailure("Не удалось обработать запрос авторизации"))
            }
    }
