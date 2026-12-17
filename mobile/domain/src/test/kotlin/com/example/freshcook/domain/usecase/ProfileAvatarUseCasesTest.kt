package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.repository.ProfileAvatarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Regression tests for profile avatar use cases. */
class ProfileAvatarUseCasesTest {
    /** Test double for avatars operations. */
    private class FakeAvatars : ProfileAvatarRepository {
        private val values = mutableMapOf<String, MutableStateFlow<String?>>()

        /** Implements observe for the test double without production services. */
        override fun observe(userId: String) = values.getOrPut(userId) { MutableStateFlow(null) }

        /** Implements save for the test double without production services. */
        override suspend fun save(
            userId: String,
            imageUri: String?,
        ): DomainResult<Unit> {
            observe(userId).value = imageUri
            return DomainResult.Success(Unit)
        }
    }

    /** Test case: saves replaces and removes avatar without changing other account. */
    @Test
    fun savesReplacesAndRemovesAvatarWithoutChangingOtherAccount() =
        runBlocking {
            val repository = FakeAvatars()
            val observe = ObserveProfileAvatarUseCase(repository)
            val save = SaveProfileAvatarUseCase(repository)
            assertEquals(DomainResult.Success(Unit), save("a", "photo-a"))
            assertEquals(DomainResult.Success(Unit), save("b", "photo-b"))
            assertEquals("photo-a", observe("a").first())
            save("a", "replacement")
            assertEquals("replacement", observe("a").first())
            save("a", null)
            assertNull(observe("a").first())
            assertEquals("photo-b", observe("b").first())
        }

    /** Test case: rejects missing account or blank image. */
    @Test
    fun rejectsMissingAccountOrBlankImage() =
        runBlocking {
            val save = SaveProfileAvatarUseCase(FakeAvatars())
            assertEquals(DomainResult.Failure(DomainError.AuthenticationRequired), save("", "photo"))
            assertEquals(
                DomainResult.Failure(DomainError.InvalidInput("avatar", "Фотография не выбрана")),
                save("a", " "),
            )
        }
}
