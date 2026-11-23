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
    abstract fun products(): ProductDao

    abstract fun stock(): StockDao

    abstract fun recipes(): RecipeDao

    abstract fun mealPlan(): MealPlanDao

    abstract fun shopping(): ShoppingDao
}
