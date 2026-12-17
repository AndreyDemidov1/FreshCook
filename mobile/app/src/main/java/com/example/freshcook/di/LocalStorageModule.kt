package com.example.freshcook.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.freshcook.data.local.db.FreshCookDatabase
import com.example.freshcook.data.local.db.MIGRATION_1_2
import com.example.freshcook.data.local.db.MealPlanDao
import com.example.freshcook.data.local.db.ProductDao
import com.example.freshcook.data.local.db.RecipeDao
import com.example.freshcook.data.local.db.ShoppingDao
import com.example.freshcook.data.local.db.StockDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Hilt providers for Room database access and preference storage. */
@Module
@InstallIn(SingletonComponent::class)
object LocalStorageModule {
    /** Provides database for dependency injection. */
    @Provides @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): FreshCookDatabase =
        Room
            .databaseBuilder(context, FreshCookDatabase::class.java, "freshcook.db")
            .setDriver(BundledSQLiteDriver())
            .addMigrations(MIGRATION_1_2)
            .build()

    /** Provides products for dependency injection. */
    @Provides fun provideProducts(db: FreshCookDatabase): ProductDao = db.products()

    /** Provides stock for dependency injection. */
    @Provides fun provideStock(db: FreshCookDatabase): StockDao = db.stock()

    /** Provides recipes for dependency injection. */
    @Provides fun provideRecipes(db: FreshCookDatabase): RecipeDao = db.recipes()

    /** Provides meal plan for dependency injection. */
    @Provides fun provideMealPlan(db: FreshCookDatabase): MealPlanDao = db.mealPlan()

    /** Provides shopping for dependency injection. */
    @Provides fun provideShopping(db: FreshCookDatabase): ShoppingDao = db.shopping()

    /** Provides settings store for dependency injection. */
    @Provides @Singleton
    fun provideSettingsStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = PreferenceDataStoreFactory.create(produceFile = { context.preferencesDataStoreFile("freshcook_settings") })
}
