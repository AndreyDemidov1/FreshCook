package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AuthUser
import kotlinx.coroutines.flow.StateFlow

/** Domain contract for user authentication, session lifecycle and account operations. */
interface AuthRepository {
    val currentUser: StateFlow<AuthUser?>

    /** Восстанавливает сохранённую сессию; не требует повторного ввода пароля. */
    suspend fun restoreSession(): DomainResult<Unit>

    /** Принудительно обновляет JWT после отказа сервера, даже если локальный срок не истёк. */
    suspend fun refreshSession(): DomainResult<Unit>

    /** Authenticates using the supplied credentials. */
    suspend fun signIn(
        email: String,
        password: String,
    ): DomainResult<AuthUser>

    /** Если у проекта включено подтверждение email, возвращает null до подтверждения. */
    suspend fun register(
        name: String,
        email: String,
        password: String,
    ): DomainResult<AuthUser?>

    /** Requests a password recovery email for the supplied address. */
    suspend fun requestPasswordReset(email: String): DomainResult<Unit>

    /** Updates the authenticated user display name. */
    suspend fun updateDisplayName(name: String): DomainResult<AuthUser>

    /** Signs out the authenticated user. */
    suspend fun signOut(): DomainResult<Unit>

    /** Requests deletion of the authenticated account. */
    suspend fun deleteAccount(): DomainResult<Unit>
}
