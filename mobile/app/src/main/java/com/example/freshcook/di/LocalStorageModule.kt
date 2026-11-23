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

@Module
@InstallIn(SingletonComponent::class)
object LocalStorageModule {
    @Provides @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): FreshCookDatabase =
        Room
            .databaseBuilder(context, FreshCookDatabase::class.java, "freshcook.db")
            .setDriver(BundledSQLiteDriver())
            .addMigrations(MIGRATION_1_2)
            .build()

    @Provides fun provideProducts(db: FreshCookDatabase): ProductDao = db.products()

    @Provides fun provideStock(db: FreshCookDatabase): StockDao = db.stock()

    @Provides fun provideRecipes(db: FreshCookDatabase): RecipeDao = db.recipes()

    @Provides fun provideMealPlan(db: FreshCookDatabase): MealPlanDao = db.mealPlan()

    @Provides fun provideShopping(db: FreshCookDatabase): ShoppingDao = db.shopping()

    @Provides @Singleton
    fun provideSettingsStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = PreferenceDataStoreFactory.create(produceFile = { context.preferencesDataStoreFile("freshcook_settings") })
}
