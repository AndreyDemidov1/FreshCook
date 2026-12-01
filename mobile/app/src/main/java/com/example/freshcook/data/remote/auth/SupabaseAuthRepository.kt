package com.example.freshcook.data.remote.auth

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AuthUser
import com.example.freshcook.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseAuthRepository
    @Inject
    constructor(
        private val api: SupabaseAuthApi,
        private val storage: EncryptedSessionStore,
        private val tokenProvider: InMemoryAccessTokenProvider,
        private val json: Json,
    ) : AuthRepository {
        private val mutex = Mutex()
        private val mutableUser = MutableStateFlow<AuthUser?>(null)
        override val currentUser: StateFlow<AuthUser?> = mutableUser

        override suspend fun restoreSession(): DomainResult<Unit> =
            mutex.withLock {
                val session = withContext(Dispatchers.IO) { storage.read() } ?: return@withLock DomainResult.Success(Unit)
                if (session.expiresAt > System.currentTimeMillis() / 1000 + 60) {
                    tokenProvider.updateAccessToken(session.accessToken)
                    mutableUser.value = session.user()
                    return@withLock DomainResult.Success(Unit)
                }
                return@withLock call {
                    val response = api.refresh(refresh = RefreshDto(session.refreshToken))
                    val updated = sessionFromResponse(response, session.user())
                    remember(updated)
                    Unit
                }
            }

        override suspend fun refreshSession(): DomainResult<Unit> =
            mutex.withLock {
                val session =
                    withContext(Dispatchers.IO) { storage.read() }
                        ?: return@withLock DomainResult.Failure(DomainError.AuthenticationRequired)
                call {
                    val response = api.refresh(refresh = RefreshDto(session.refreshToken))
                    remember(sessionFromResponse(response, session.user()))
                    Unit
                }
            }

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

        override suspend fun requestPasswordReset(email: String): DomainResult<Unit> =
            call {
                api.recover(RecoverDto(email))
                Unit
            }

        override suspend fun updateDisplayName(name: String): DomainResult<AuthUser> =
            mutex.withLock {
                val current =
                    withContext(Dispatchers.IO) { storage.read() }
                        ?: return@withLock DomainResult.Failure(DomainError.AuthenticationRequired)
                call {
                    val remote = api.updateUser(UpdateAccountDto(mapOf("display_name" to name)))
                    // Поддерживаем профиль PostgreSQL в согласованном состоянии с auth.users.
                    api.updateProfileName("eq.${current.userId}", mapOf("display_name" to name))
                    val updated = current.copy(displayName = remote.metadata["display_name"]?.jsonPrimitive?.contentOrNull ?: name)
                    remember(updated)
                    updated.user()
                }
            }

        override suspend fun deleteAccount(): DomainResult<Unit> =
            mutex.withLock {
                if (mutableUser.value == null) return@withLock DomainResult.Failure(DomainError.AuthenticationRequired)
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
                        withContext(Dispatchers.IO) { storage.clear() }
                        tokenProvider.updateAccessToken(null)
                        mutableUser.value = null
                        DomainResult.Success(Unit)
                    }
                }
            }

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
                withContext(Dispatchers.IO) { storage.clear() }
                tokenProvider.updateAccessToken(null)
                mutableUser.value = null
                DomainResult.Success(Unit)
            }

        private fun StoredSession.user() = AuthUser(userId, email, displayName)

        private suspend fun remember(session: StoredSession) {
            withContext(Dispatchers.IO) { storage.write(session) }
            tokenProvider.updateAccessToken(session.accessToken)
            mutableUser.value = session.user()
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
                System.currentTimeMillis() / 1000 + response.expiresIn.coerceAtLeast(30),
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
            } catch (_: IOException) {
                DomainResult.Failure(DomainError.Offline)
            } catch (error: HttpException) {
                val status = error.code()
                val reason =
                    try {
                        error
                            .response()
                            ?.errorBody()
                            ?.string()
                            ?.let { json.decodeFromString<AuthApiErrorDto>(it) }
                    } catch (_: Exception) {
                        null
                    }
                val message =
                    when (status) {
                        400, 401 -> "Неверные данные или истёк срок действия сессии"
                        403 -> "Доступ запрещён. Проверь подтверждение электронной почты"
                        422 -> "Данные не приняты сервером: ${reason?.message ?: reason?.msg ?: "проверь поля"}"
                        429 -> "Слишком много попыток. Попробуй позже"
                        else -> "Ошибка сервера авторизации ($status)"
                    }
                DomainResult.Failure(DomainError.ExternalFailure(message))
            } catch (_: Exception) {
                DomainResult.Failure(DomainError.ExternalFailure("Не удалось обработать запрос авторизации"))
            }
    }
