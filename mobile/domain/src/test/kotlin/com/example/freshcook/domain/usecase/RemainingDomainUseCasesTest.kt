package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AppThemeMode
import com.example.freshcook.domain.model.AuthUser
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.model.UserSettings
import com.example.freshcook.domain.repository.AuthRepository
import com.example.freshcook.domain.repository.ProductStockWriter
import com.example.freshcook.domain.repository.SettingsRepository
import com.example.freshcook.domain.testutil.FakeMealPlanRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Covers account mutations, settings, stock deletion and meal plan observation. */
class RemainingDomainUseCasesTest {
    /** A blank batch ID is rejected and a valid ID is forwarded to the writer. */
    @Test
    fun deletionValidatesIdAndPropagatesFailure() =
        runBlocking {
            val writer = mockk<ProductStockWriter>()
            val failure = DomainResult.Failure(DomainError.StorageFailure("disk"))
            coEvery { writer.delete("batch") } returns failure
            val delete = DeleteProductStockUseCase(writer)
            assertTrue(delete("") is DomainResult.Failure)
            coVerify(exactly = 0) { writer.delete(any()) }
            assertEquals(failure, delete("batch"))
            coVerify(exactly = 1) { writer.delete("batch") }
        }

    /** Observers receive the actual selections from the repository. */
    @Test
    fun mealPlanObservationReturnsSelections() =
        runBlocking {
            val selection = MealPlanSelection("recipe", 3)
            val repository = FakeMealPlanRepository().apply { selections.add(selection) }
            assertEquals(listOf(selection), ObserveMealPlanUseCase(repository)().first())
        }

    /** Settings are read and changes are forwarded without swallowing errors. */
    @Test
    fun settingsObservationAndMutations() =
        runBlocking {
            val repository = mockk<SettingsRepository>()
            val settings = UserSettings(AppThemeMode.DARK, false)
            val failure = DomainResult.Failure(DomainError.StorageFailure("disk"))
            every { repository.observeSettings() } returns flowOf(settings)
            coEvery { repository.setThemeMode(AppThemeMode.LIGHT) } returns DomainResult.Success(Unit)
            coEvery { repository.setExpiryNotificationsEnabled(true) } returns failure
            assertEquals(settings, ObserveUserSettingsUseCase(repository)().first())
            assertEquals(DomainResult.Success(Unit), SetThemeModeUseCase(repository)(AppThemeMode.LIGHT))
            assertEquals(failure, SetExpiryNotificationsUseCase(repository)(true))
            coVerify(exactly = 1) { repository.setThemeMode(AppThemeMode.LIGHT) }
            coVerify(exactly = 1) { repository.setExpiryNotificationsEnabled(true) }
        }

    /** Registration validates fields and preserves the pending-email-confirmation result. */
    @Test
    fun registrationValidatesAndNormalizesInput() =
        runBlocking {
            val repository = mockk<AuthRepository>()
            val register = RegisterUseCase(repository, ValidateAuthUseCase())
            coEvery { repository.register("User", "user@example.org", "password123") } returns DomainResult.Success(null)
            assertTrue(register("U", "user@example.org", "password123") is DomainResult.Failure)
            assertTrue(register("User", "invalid", "password123") is DomainResult.Failure)
            assertTrue(register("User", "user@example.org", "short") is DomainResult.Failure)
            coVerify(exactly = 0) { repository.register(any(), any(), any()) }
            assertEquals(DomainResult.Success(null), register(" User ", " user@example.org ", "password123"))
            coVerify(exactly = 1) { repository.register("User", "user@example.org", "password123") }
        }

    /** Recovery validates addresses and propagates an offline error. */
    @Test
    fun passwordResetPreservesNetworkFailure() =
        runBlocking {
            val repository = mockk<AuthRepository>()
            val reset = ResetPasswordUseCase(repository, ValidateAuthUseCase())
            val failure = DomainResult.Failure(DomainError.Offline)
            coEvery { repository.requestPasswordReset("user@example.org") } returns failure
            assertTrue(reset("invalid") is DomainResult.Failure)
            coVerify(exactly = 0) { repository.requestPasswordReset(any()) }
            assertEquals(failure, reset(" user@example.org "))
            coVerify(exactly = 1) { repository.requestPasswordReset("user@example.org") }
        }

    /** Profile updates validate and trim the new name before saving. */
    @Test
    fun profileNameUpdateValidatesAndNormalizesInput() =
        runBlocking {
            val repository = mockk<AuthRepository>()
            val update = UpdateProfileNameUseCase(repository, ValidateAuthUseCase())
            val user = AuthUser("id", "user@example.org", "New name")
            coEvery { repository.updateDisplayName("New name") } returns DomainResult.Success(user)
            assertTrue(update(" ") is DomainResult.Failure)
            coVerify(exactly = 0) { repository.updateDisplayName(any()) }
            assertEquals(DomainResult.Success(user), update(" New name "))
            coVerify(exactly = 1) { repository.updateDisplayName("New name") }
        }
}
