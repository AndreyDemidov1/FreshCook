package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AuthUser
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.repository.AuthRepository
import com.example.freshcook.domain.repository.ExpiryReminderGateway
import com.example.freshcook.domain.repository.PhotoStore
import com.example.freshcook.domain.scanner.AmbientLightSensor
import com.example.freshcook.domain.testutil.FakeProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SessionAndHardwareUseCasesTest {
    @Test fun lookupRestoresSessionAndRetriesOnceAfterRefresh() =
        runBlocking {
            val product = Product("milk", "Молоко", gtin = "4601234567893")
            val products = FakeProductRepository().apply { remote = DomainResult.Failure(DomainError.AuthenticationRequired) }
            val auth = FakeAuth { products.remote = DomainResult.Success(product) }
            val lookup = LookupProductWithSessionUseCase(LookupProductUseCase(products), auth)

            assertEquals(DomainResult.Success(product), lookup("4601234567893"))
            assertEquals(1, auth.restores)
            assertEquals(1, auth.refreshes)
            assertEquals(2, products.remoteCalls)
            assertEquals(1, products.saveCalls)
        }

    @Test fun lookupDoesNotRetryIndefinitely() =
        runBlocking {
            val failure = DomainResult.Failure(DomainError.AuthenticationRequired)
            val products = FakeProductRepository().apply { remote = failure }
            val auth = FakeAuth()
            val lookup = LookupProductWithSessionUseCase(LookupProductUseCase(products), auth)

            assertEquals(failure, lookup("4601234567893"))
            assertEquals(1, auth.refreshes)
            assertEquals(2, products.remoteCalls)
        }

    @Test fun lookupDoesNotRefreshWhenSignedOut() =
        runBlocking {
            val products = FakeProductRepository().apply { remote = DomainResult.Failure(DomainError.AuthenticationRequired) }
            val auth = FakeAuth().apply { currentUser.value = null }
            val lookup = LookupProductWithSessionUseCase(LookupProductUseCase(products), auth)

            assertEquals(DomainResult.Failure(DomainError.AuthenticationRequired), lookup("4601234567893"))
            assertEquals(0, auth.refreshes)
            assertEquals(1, products.remoteCalls)
        }

    @Test fun offlineLookupPreservesErrorWithoutRefreshing() =
        runBlocking {
            val products = FakeProductRepository().apply { remote = DomainResult.Failure(DomainError.Offline) }
            val auth = FakeAuth()
            val lookup = LookupProductWithSessionUseCase(LookupProductUseCase(products), auth)

            assertEquals(DomainResult.Failure(DomainError.Offline), lookup("4601234567893"))
            assertEquals(0, auth.refreshes)
        }

    @Test fun accountOperationsDelegateToRepository() =
        runBlocking {
            val auth = FakeAuth()
            assertSame(auth.currentUser, ObserveCurrentUserUseCase(auth)())
            assertEquals(DomainResult.Success(Unit), RestoreSessionUseCase(auth)())
            assertEquals(DomainResult.Success(Unit), SignOutUseCase(auth)())
            assertEquals(DomainResult.Success(Unit), DeleteAccountUseCase(auth)())
            assertEquals(1, auth.restores)
            assertEquals(1, auth.signOuts)
            assertEquals(1, auth.deletions)
        }

    @Test fun photoImportDelegatesWithoutAndroidTypes() =
        runBlocking {
            var received: String? = null
            val importPhoto =
                ImportPhotoUseCase(
                    PhotoStore { source ->
                        received = source
                        "file:///private/photo.jpg"
                    },
                )
            assertEquals("file:///private/photo.jpg", importPhoto("content://image/1"))
            assertEquals("content://image/1", received)
        }

    @Test fun lowLightUsesThresholdAndHandlesMissingSensor() =
        runBlocking {
            val sensor = AmbientLightSensor { flowOf(null, 0f, 20f, 35f, 60f, 34f, null) }
            assertEquals(listOf(null, true, false, true, null), ObserveLowLightUseCase(sensor)().toList())
        }

    @Test fun expiryReminderOperationsDelegateToPlatformBoundary() =
        runBlocking {
            var cancelled = false
            var requested = false
            val gateway =
                object : ExpiryReminderGateway {
                    override fun isAllowed() = true

                    override fun cancelVisible() {
                        cancelled = true
                    }

                    override fun requestCheck(): String {
                        requested = true
                        return "check-1"
                    }

                    override suspend fun awaitCheck(id: String): String? = if (id == "check-1") "Done" else null
                }
            val reminders = ManageExpiryRemindersUseCase(gateway)
            assertEquals(true, reminders.isAllowed())
            assertEquals("Done", reminders.awaitCheck(reminders.requestCheck()))
            assertEquals(null, reminders.awaitCheck("other"))
            reminders.cancelVisible()
            assertEquals(true, cancelled)
            assertEquals(true, requested)
        }

    private class FakeAuth(
        private val onRefresh: () -> Unit = {},
    ) : AuthRepository {
        override val currentUser = MutableStateFlow<AuthUser?>(AuthUser("user", "user@example.com", "User"))
        var restores = 0
        var refreshes = 0
        var signOuts = 0
        var deletions = 0

        override suspend fun restoreSession(): DomainResult<Unit> {
            restores++
            return DomainResult.Success(Unit)
        }

        override suspend fun refreshSession(): DomainResult<Unit> {
            refreshes++
            onRefresh()
            return DomainResult.Success(Unit)
        }

        override suspend fun signIn(
            email: String,
            password: String,
        ): DomainResult<AuthUser> = error("Not used")

        override suspend fun register(
            name: String,
            email: String,
            password: String,
        ): DomainResult<AuthUser?> = error("Not used")

        override suspend fun requestPasswordReset(email: String): DomainResult<Unit> = error("Not used")

        override suspend fun updateDisplayName(name: String): DomainResult<AuthUser> = error("Not used")

        override suspend fun signOut(): DomainResult<Unit> {
            signOuts++
            currentUser.value = null
            return DomainResult.Success(Unit)
        }

        override suspend fun deleteAccount(): DomainResult<Unit> {
            deletions++
            currentUser.value = null
            return DomainResult.Success(Unit)
        }
    }
}
