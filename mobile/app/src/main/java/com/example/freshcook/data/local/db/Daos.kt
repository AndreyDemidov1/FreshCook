package com.example.freshcook.data.local.db

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProductEntity?

    @Query("SELECT * FROM products WHERE gtin = :gtin LIMIT 1")
    suspend fun getByGtin(gtin: String): ProductEntity?

    @Query("SELECT * FROM products")
    suspend fun getAll(): List<ProductEntity>

    @Query("SELECT * FROM products")
    fun observeAll(): Flow<List<ProductEntity>>

    @Upsert
    suspend fun upsert(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun delete(id: String): Int
}

@Dao
interface StockDao {
    @Query("SELECT * FROM stock_batches ORDER BY id")
    suspend fun getAll(): List<StockBatchEntity>

    @Query("SELECT * FROM stock_batches ORDER BY id")
    fun observeAll(): Flow<List<StockBatchEntity>>

    @Query("SELECT * FROM stock_batches WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): StockBatchEntity?

    @Query("SELECT COUNT(*) FROM stock_batches WHERE productId = :productId")
    suspend fun countForProduct(productId: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(batch: StockBatchEntity)

    @Update
    suspend fun update(batch: StockBatchEntity): Int

    @Query("DELETE FROM stock_batches WHERE id = :id")
    suspend fun delete(id: String): Int
}

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): RecipeEntity?

    @Query("SELECT * FROM recipes ORDER BY title")
    suspend fun getAll(): List<RecipeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(recipe: RecipeEntity)

    @Query("DELETE FROM recipes WHERE id = :id AND id LIKE 'personal:%'")
    suspend fun deletePersonal(id: String): Int

    @Query("SELECT * FROM recipe_searches WHERE query = :query LIMIT 1")
    suspend fun searchCache(query: String): RecipeSearchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSearchCache(cache: RecipeSearchEntity)
}

@Dao
interface MealPlanDao {
    @Query("SELECT * FROM meal_plan_selections ORDER BY recipeId")
    fun observe(): Flow<List<MealPlanEntity>>

    @Query("SELECT * FROM meal_plan_selections ORDER BY recipeId")
    suspend fun getAll(): List<MealPlanEntity>

    @Query("SELECT * FROM meal_plan_selections WHERE recipeId = :recipeId LIMIT 1")
    suspend fun get(recipeId: String): MealPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(selection: MealPlanEntity)

    @Query("UPDATE meal_plan_selections SET portions = :portions WHERE recipeId = :recipeId")
    suspend fun setPortions(
        recipeId: String,
        portions: Int,
    ): Int

    @Query("DELETE FROM meal_plan_selections WHERE recipeId = :recipeId")
    suspend fun delete(recipeId: String): Int
}

@Dao
interface ShoppingDao {
    @Query("SELECT * FROM shopping_items ORDER BY name")
    fun observe(): Flow<List<ShoppingItemEntity>>

    @Query("SELECT * FROM shopping_items ORDER BY name")
    suspend fun getAll(): List<ShoppingItemEntity>

    @Query("SELECT * FROM shopping_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ShoppingItemEntity?

    @Query("DELETE FROM shopping_items WHERE source = 'GENERATED'")
    suspend fun deleteGenerated()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ShoppingItemEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(items: List<ShoppingItemEntity>)

    @Query("DELETE FROM shopping_items WHERE id = :id AND source = 'MANUAL'")
    suspend fun deleteManual(id: String): Int

    @Query("UPDATE shopping_items SET checked = :checked WHERE id = :id AND source = 'GENERATED'")
    suspend fun setGeneratedChecked(
        id: String,
        checked: Boolean,
    ): Int

    @Query("UPDATE shopping_items SET checked = :checked WHERE id = :id AND source = 'MANUAL'")
    suspend fun setManualChecked(
        id: String,
        checked: Boolean,
    ): Int
}
