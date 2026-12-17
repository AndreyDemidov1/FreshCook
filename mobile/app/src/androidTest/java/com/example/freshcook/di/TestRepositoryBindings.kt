package com.example.freshcook.di

import com.example.freshcook.data.local.preferences.DataStoreProfileAvatarRepository
import com.example.freshcook.data.local.preferences.DataStoreSettingsRepository
import com.example.freshcook.data.local.repository.RoomMealPlanRepository
import com.example.freshcook.data.local.repository.RoomProductRepository
import com.example.freshcook.data.local.repository.RoomProductStockWriter
import com.example.freshcook.data.local.repository.RoomRecipeRepository
import com.example.freshcook.data.local.repository.RoomShoppingRepository
import com.example.freshcook.data.remote.auth.EncryptedSessionStore
import com.example.freshcook.data.remote.auth.SessionStore
import com.example.freshcook.data.remote.auth.SupabaseAuthRepository
import com.example.freshcook.data.remote.auth.SupabaseEmailAuthRepository
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.BatchDeduction
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.repository.AuthRepository
import com.example.freshcook.domain.repository.EmailAuthRepository
import com.example.freshcook.domain.repository.MealPlanRepository
import com.example.freshcook.domain.repository.ProductRepository
import com.example.freshcook.domain.repository.ProductStockWriter
import com.example.freshcook.domain.repository.ProfileAvatarRepository
import com.example.freshcook.domain.repository.RecipeRepository
import com.example.freshcook.domain.repository.SettingsRepository
import com.example.freshcook.domain.repository.ShoppingRepository
import com.example.freshcook.domain.repository.StockRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Singleton

/** Hilt bindings connecting repository interfaces to concrete data implementations. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [RepositoryBindings::class])
abstract class TestRepositoryBindings {
    /** Binds the concrete session store implementation to its interface. */
    @Binds @Singleton
    abstract fun bindSessionStore(impl: EncryptedSessionStore): SessionStore

    /** Binds the concrete authentication implementation to its interface. */
    @Binds @Singleton
    abstract fun bindAuthentication(impl: SupabaseAuthRepository): AuthRepository

    /** Binds the concrete email authentication implementation to its interface. */
    @Binds @Singleton
    abstract fun bindEmailAuthentication(impl: SupabaseEmailAuthRepository): EmailAuthRepository

    /** Binds the concrete product stock writer implementation to its interface. */
    @Binds @Singleton
    abstract fun bindProductStockWriter(impl: RoomProductStockWriter): ProductStockWriter

    /** Binds the concrete products implementation to its interface. */
    @Binds @Singleton
    abstract fun bindProducts(impl: RoomProductRepository): ProductRepository

    /** Binds the concrete recipes implementation to its interface. */
    @Binds @Singleton
    abstract fun bindRecipes(impl: RoomRecipeRepository): RecipeRepository

    /** Binds the concrete meal plan implementation to its interface. */
    @Binds @Singleton
    abstract fun bindMealPlan(impl: RoomMealPlanRepository): MealPlanRepository

    /** Binds the concrete shopping implementation to its interface. */
    @Binds @Singleton
    abstract fun bindShopping(impl: RoomShoppingRepository): ShoppingRepository

    /** Binds the concrete profile avatar implementation to its interface. */
    @Binds @Singleton
    abstract fun bindProfileAvatar(impl: DataStoreProfileAvatarRepository): ProfileAvatarRepository

    companion object {
        @Provides @Singleton
        fun provideFakeStock(): TestStockRepository = TestStockRepository()
    }

    @Binds
    abstract fun bindStock(impl: TestStockRepository): StockRepository

    /** Binds the concrete settings implementation to its interface. */
    @Binds @Singleton
    abstract fun bindSettings(impl: DataStoreSettingsRepository): SettingsRepository
}

/** In-memory fixture; no Room database or network is accessed by stock UI tests. */
class TestStockRepository : StockRepository {
    val entries = MutableStateFlow<List<StockEntry>>(emptyList())

    @Volatile
    var fail = false

    override fun observeEntries(): Flow<List<StockEntry>> =
        entries.map {
            check(!fail) { "Test storage failure" }
            it
        }

    override fun observeBatches(): Flow<List<StockBatch>> = observeEntries().map { list -> list.map { it.batch } }

    override suspend fun getEntries(): List<StockEntry> = entries.value

    override suspend fun getBatches(): List<StockBatch> = entries.value.map { it.batch }

    override suspend fun getBatch(id: String): StockBatch? = getBatches().firstOrNull { it.id == id }

    override suspend fun addBatch(batch: StockBatch): DomainResult<Unit> = error("Not used in screen tests")

    override suspend fun updateBatch(batch: StockBatch): DomainResult<Unit> = error("Not used in screen tests")

    override suspend fun deleteBatch(id: String): DomainResult<Unit> = error("Not used in screen tests")

    override suspend fun deductAtomically(deductions: List<BatchDeduction>): DomainResult<Unit> = error("Not used in screen tests")
}
