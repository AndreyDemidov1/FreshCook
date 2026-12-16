package com.example.freshcook.data.local.db

import androidx.room3.Database
import androidx.room3.RoomDatabase

/** Room 3: таблицы бизнес-данных и кеша каталога, не настройки пользователя. */
@Database(
    entities = [
        ProductEntity::class,
        StockBatchEntity::class,
        RecipeEntity::class,
        RecipeSearchEntity::class,
        MealPlanEntity::class,
        ShoppingItemEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class FreshCookDatabase : RoomDatabase() {
    /** Returns the Room DAO for products records. */
    abstract fun products(): ProductDao

    /** Returns the Room DAO for stock records. */
    abstract fun stock(): StockDao

    /** Returns the Room DAO for recipes records. */
    abstract fun recipes(): RecipeDao

    /** Returns the Room DAO for meal plan records. */
    abstract fun mealPlan(): MealPlanDao

    /** Returns the Room DAO for shopping records. */
    abstract fun shopping(): ShoppingDao
}
