package com.example.freshcook.data.local.db

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** Room persistence model for product data. */
@Entity(tableName = "products", indices = [Index(value = ["gtin"], unique = true)])
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val categoryId: String?,
    val gtin: String?,
    val imageUrl: String?,
    val customImageUri: String?,
)

/** Room persistence model for stock batch data. */
@Entity(
    tableName = "stock_batches",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index(value = ["productId"])],
)
data class StockBatchEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val quantity: String,
    val unit: String,
    val expiryDate: String?,
    val storageZoneId: String,
    val locationId: String?,
    @ColumnInfo(defaultValue = "0") val confirmedUsableWithoutExpiry: Boolean,
)

/** Room persistence model for recipe data. */
@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val baseServings: Int,
    val ingredientsJson: String,
    val stepsJson: String,
    val imageUrl: String?,
)

/** Room persistence model for recipe search data. */
@Entity(tableName = "recipe_searches")
data class RecipeSearchEntity(
    @PrimaryKey val query: String,
    val summariesJson: String,
    val updatedAtEpochMillis: Long,
)

/** Room persistence model for meal plan data. */
@Entity(tableName = "meal_plan_selections")
data class MealPlanEntity(
    @PrimaryKey val recipeId: String,
    val portions: Int,
)

/** Room persistence model for shopping item data. */
@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val quantity: String,
    val unit: String,
    val source: String,
    val checked: Boolean,
    val productId: String?,
)
