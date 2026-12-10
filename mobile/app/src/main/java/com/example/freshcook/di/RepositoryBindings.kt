package com.example.freshcook.di

import com.example.freshcook.data.local.preferences.DataStoreProfileAvatarRepository
import com.example.freshcook.data.local.preferences.DataStoreSettingsRepository
import com.example.freshcook.data.local.repository.RoomMealPlanRepository
import com.example.freshcook.data.local.repository.RoomProductRepository
import com.example.freshcook.data.local.repository.RoomProductStockWriter
import com.example.freshcook.data.local.repository.RoomRecipeRepository
import com.example.freshcook.data.local.repository.RoomShoppingRepository
import com.example.freshcook.data.local.repository.RoomStockRepository
import com.example.freshcook.data.remote.auth.EncryptedSessionStore
import com.example.freshcook.data.remote.auth.SessionStore
import com.example.freshcook.data.remote.auth.SupabaseAuthRepository
import com.example.freshcook.data.remote.auth.SupabaseEmailAuthRepository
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
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindings {
    @Binds @Singleton
    abstract fun bindSessionStore(impl: EncryptedSessionStore): SessionStore

    @Binds @Singleton
    abstract fun bindAuthentication(impl: SupabaseAuthRepository): AuthRepository

    @Binds @Singleton
    abstract fun bindEmailAuthentication(impl: SupabaseEmailAuthRepository): EmailAuthRepository

    @Binds @Singleton
    abstract fun bindProductStockWriter(impl: RoomProductStockWriter): ProductStockWriter

    @Binds @Singleton
    abstract fun bindProducts(impl: RoomProductRepository): ProductRepository

    @Binds @Singleton
    abstract fun bindStock(impl: RoomStockRepository): StockRepository

    @Binds @Singleton
    abstract fun bindRecipes(impl: RoomRecipeRepository): RecipeRepository

    @Binds @Singleton
    abstract fun bindMealPlan(impl: RoomMealPlanRepository): MealPlanRepository

    @Binds @Singleton
    abstract fun bindShopping(impl: RoomShoppingRepository): ShoppingRepository

    @Binds @Singleton
    abstract fun bindProfileAvatar(impl: DataStoreProfileAvatarRepository): ProfileAvatarRepository

    @Binds @Singleton
    abstract fun bindSettings(impl: DataStoreSettingsRepository): SettingsRepository
}
