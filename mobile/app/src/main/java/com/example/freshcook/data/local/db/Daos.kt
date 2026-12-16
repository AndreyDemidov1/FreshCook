package com.example.freshcook.data.local.db

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

/** Room queries and mutations for product records. */
@Dao
interface ProductDao {
    /** Queries the row with the supplied identifier, or null if absent. */
    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProductEntity?

    /** Queries a product row by GTIN. */
    @Query("SELECT * FROM products WHERE gtin = :gtin LIMIT 1")
    suspend fun getByGtin(gtin: String): ProductEntity?

    /** Queries all rows managed by this DAO. */
    @Query("SELECT * FROM products")
    suspend fun getAll(): List<ProductEntity>

    /** Observes changes to rows managed by this DAO. */
    @Query("SELECT * FROM products")
    fun observeAll(): Flow<List<ProductEntity>>

    /** Inserts the supplied row or updates its existing value. */
    @Upsert
    suspend fun upsert(product: ProductEntity)

    /** Deletes the specified product row. */
    @Query("DELETE FROM products WHERE id = :id")
    suspend fun delete(id: String): Int
}

/** Room queries and mutations for stock records. */
@Dao
interface StockDao {
    /** Queries all rows managed by this DAO. */
    @Query("SELECT * FROM stock_batches ORDER BY id")
    suspend fun getAll(): List<StockBatchEntity>

    /** Observes changes to rows managed by this DAO. */
    @Query("SELECT * FROM stock_batches ORDER BY id")
    fun observeAll(): Flow<List<StockBatchEntity>>

    /** Queries the row with the supplied identifier, or null if absent. */
    @Query("SELECT * FROM stock_batches WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): StockBatchEntity?

    /** Counts stock batches belonging to the specified product. */
    @Query("SELECT COUNT(*) FROM stock_batches WHERE productId = :productId")
    suspend fun countForProduct(productId: String): Int

    /** Inserts the supplied row. */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(batch: StockBatchEntity)

    /** Updates the supplied stock batch row. */
    @Update
    suspend fun update(batch: StockBatchEntity): Int

    /** Deletes the specified stock row. */
    @Query("DELETE FROM stock_batches WHERE id = :id")
    suspend fun delete(id: String): Int
}

/** Room queries and mutations for recipe records. */
@Dao
interface RecipeDao {
    /** Queries the row with the supplied identifier, or null if absent. */
    @Query("SELECT * FROM recipes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): RecipeEntity?

    /** Queries all rows managed by this DAO. */
    @Query("SELECT * FROM recipes ORDER BY title")
    suspend fun getAll(): List<RecipeEntity>

    /** Inserts the supplied row or updates its existing value. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(recipe: RecipeEntity)

    /** Deletes a personal recipe by identifier. */
    @Query("DELETE FROM recipes WHERE id = :id AND id LIKE 'personal:%'")
    suspend fun deletePersonal(id: String): Int

    /** Reads cached recipe search results for the supplied query. */
    @Query("SELECT * FROM recipe_searches WHERE query = :query LIMIT 1")
    suspend fun searchCache(query: String): RecipeSearchEntity?

    /** Persists the recipe search cache entry. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSearchCache(cache: RecipeSearchEntity)
}

/** Room queries and mutations for meal plan records. */
@Dao
interface MealPlanDao {
    /** Observes changes to meal plan records. */
    @Query("SELECT * FROM meal_plan_selections ORDER BY recipeId")
    fun observe(): Flow<List<MealPlanEntity>>

    /** Queries all rows managed by this DAO. */
    @Query("SELECT * FROM meal_plan_selections ORDER BY recipeId")
    suspend fun getAll(): List<MealPlanEntity>

    /** Reads the meal plan row for the specified recipe, or null if absent. */
    @Query("SELECT * FROM meal_plan_selections WHERE recipeId = :recipeId LIMIT 1")
    suspend fun get(recipeId: String): MealPlanEntity?

    /** Inserts the supplied row or updates its existing value. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(selection: MealPlanEntity)

    /** Updates the portion count for the selected recipe. */
    @Query("UPDATE meal_plan_selections SET portions = :portions WHERE recipeId = :recipeId")
    suspend fun setPortions(
        recipeId: String,
        portions: Int,
    ): Int

    /** Deletes the specified meal plan row. */
    @Query("DELETE FROM meal_plan_selections WHERE recipeId = :recipeId")
    suspend fun delete(recipeId: String): Int
}

/** Room queries and mutations for shopping records. */
@Dao
interface ShoppingDao {
    /** Observes changes to shopping records. */
    @Query("SELECT * FROM shopping_items ORDER BY name")
    fun observe(): Flow<List<ShoppingItemEntity>>

    /** Queries all rows managed by this DAO. */
    @Query("SELECT * FROM shopping_items ORDER BY name")
    suspend fun getAll(): List<ShoppingItemEntity>

    /** Queries the row with the supplied identifier, or null if absent. */
    @Query("SELECT * FROM shopping_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ShoppingItemEntity?

    /** Removes generated shopping rows. */
    @Query("DELETE FROM shopping_items WHERE source = 'GENERATED'")
    suspend fun deleteGenerated()

    /** Inserts the supplied row or updates its existing value. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ShoppingItemEntity)

    /** Inserts the supplied collection of rows. */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(items: List<ShoppingItemEntity>)

    /** Deletes the specified manual shopping row. */
    @Query("DELETE FROM shopping_items WHERE id = :id AND source = 'MANUAL'")
    suspend fun deleteManual(id: String): Int

    /** Updates the checked state of a generated shopping item. */
    @Query("UPDATE shopping_items SET checked = :checked WHERE id = :id AND source = 'GENERATED'")
    suspend fun setGeneratedChecked(
        id: String,
        checked: Boolean,
    ): Int

    /** Updates the checked state of a manual shopping item. */
    @Query("UPDATE shopping_items SET checked = :checked WHERE id = :id AND source = 'MANUAL'")
    suspend fun setManualChecked(
        id: String,
        checked: Boolean,
    ): Int
}
