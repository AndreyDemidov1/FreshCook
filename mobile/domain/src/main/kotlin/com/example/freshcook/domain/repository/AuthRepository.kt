package com.example.freshcook.domain.repository

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AuthUser
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val currentUser: StateFlow<AuthUser?>

    /** Восстанавливает сохранённую сессию; не требует повторного ввода пароля. */
    suspend fun restoreSession(): DomainResult<Unit>

    /** Принудительно обновляет JWT после отказа сервера, даже если локальный срок не истёк. */
    suspend fun refreshSession(): DomainResult<Unit>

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

    suspend fun requestPasswordReset(email: String): DomainResult<Unit>

    suspend fun updateDisplayName(name: String): DomainResult<AuthUser>

    suspend fun signOut(): DomainResult<Unit>

    suspend fun deleteAccount(): DomainResult<Unit>
}
