package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AuthUser
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountAndProductValidationTest {
    private val authValidator = ValidateAuthUseCase()
    private val productValidator = ValidateProductInputUseCase()

    @Test fun emailValidation() {
        assertTrue(authValidator.email("bad address") is DomainResult.Failure)
        assertTrue(authValidator.email("name@example.com") is DomainResult.Success)
        assertTrue(authValidator.email("a..b@example.com") is DomainResult.Failure)
    }

    @Test fun passwordBoundaries() {
        assertTrue(authValidator.password("1234567") is DomainResult.Failure)
        assertTrue(authValidator.password("12345678") is DomainResult.Success)
        assertTrue(authValidator.password("x".repeat(73)) is DomainResult.Failure)
    }

    @Test fun displayNameValidation() {
        assertTrue(authValidator.name(" ") is DomainResult.Failure)
        assertEquals("Анна", (authValidator.name(" Анна ") as DomainResult.Success).value)
    }

    @Test fun quantityAndDateValidation() {
        assertTrue(valid(quantity = "abc") is DomainResult.Failure)
        assertTrue(valid(quantity = "0") is DomainResult.Failure)
        assertTrue(valid(quantity = "-1") is DomainResult.Failure)
        assertTrue(valid(quantity = "1,5", expiry = "2026-12-30") is DomainResult.Success)
        assertTrue(valid(quantity = "1,5", expiry = "30.12.2026") is DomainResult.Success)
        assertTrue(valid(quantity = "1", expiry = "31.02.2026") is DomainResult.Failure)
    }

    @Test fun unknownExpiryRequiresConfirmation() {
        val result = valid(quantity = "2") as DomainResult.Failure
        assertEquals("expiry", (result.error as DomainError.InvalidInput).field)
        assertTrue(valid(quantity = "2", confirmedWithoutExpiry = true) is DomainResult.Success)
    }

    @Test fun rejectsUnresolvedUnitAndInvalidBarcode() {
        assertTrue(valid(quantity = "1", unit = MeasurementUnit.UNKNOWN) is DomainResult.Failure)
        assertTrue(valid(quantity = "1", gtin = "abcd") is DomainResult.Failure)
    }

    @Test fun checksInvalidNameBeforeRepository() =
        runBlocking {
            var invoked = false
            val fake =
                object : AuthRepository {
                    override val currentUser = MutableStateFlow<AuthUser?>(null)

                    override suspend fun restoreSession() = DomainResult.Success(Unit)

                    override suspend fun refreshSession() = DomainResult.Success(Unit)

                    override suspend fun signIn(
                        email: String,
                        password: String,
                    ): DomainResult<AuthUser> {
                        invoked = true
                        return DomainResult.Success(AuthUser("id", email, ""))
                    }

                    override suspend fun register(
                        name: String,
                        email: String,
                        password: String,
                    ): DomainResult<AuthUser?> = DomainResult.Success(null)

                    override suspend fun requestPasswordReset(email: String) = DomainResult.Success(Unit)

                    override suspend fun updateDisplayName(name: String) = DomainResult.Success(AuthUser("id", "a@b.com", name))

                    override suspend fun signOut() = DomainResult.Success(Unit)

                    override suspend fun deleteAccount() = DomainResult.Success(Unit)
                }
            val result = SignInUseCase(fake, authValidator)("not-email", "password123")
            assertTrue(result is DomainResult.Failure)
            assertTrue(!invoked)
        }

    private fun valid(
        quantity: String,
        expiry: String = "",
        unit: MeasurementUnit = MeasurementUnit.PIECE,
        gtin: String = "",
        confirmedWithoutExpiry: Boolean = false,
    ) = productValidator("Молоко", quantity, unit, "fridge", expiry, gtin, confirmedWithoutExpiry)
}
