package com.example.freshcook.data.local.mapper

import com.example.freshcook.data.local.db.MealPlanEntity
import com.example.freshcook.data.local.db.ProductEntity
import com.example.freshcook.data.local.db.ShoppingItemEntity
import com.example.freshcook.data.local.db.StockBatchEntity
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.ShoppingItem
import com.example.freshcook.domain.model.ShoppingSource
import com.example.freshcook.domain.model.StockBatch
import java.math.BigDecimal
import java.time.LocalDate

/** Maps the receiver to its local persistence representation. */
fun Product.toEntity() = ProductEntity(id, name, categoryId, gtin, imageUrl, customImageUri)

/** Maps the receiver to the corresponding domain model. */
fun ProductEntity.toDomain() = Product(id, name, categoryId, gtin, imageUrl, customImageUri)

/** Maps the receiver to its local persistence representation. */
fun StockBatch.toEntity() =
    StockBatchEntity(
        id,
        productId,
        quantity.toPlainString(),
        unit.name,
        expiryDate?.toString(),
        storageZoneId,
        locationId,
        confirmedUsableWithoutExpiry,
    )

/** Maps the receiver to the corresponding domain model. */
fun StockBatchEntity.toDomain() =
    StockBatch(
        id = id,
        productId = productId,
        quantity = BigDecimal(quantity),
        unit = MeasurementUnit.valueOf(unit),
        expiryDate = expiryDate?.let(LocalDate::parse),
        storageZoneId = storageZoneId,
        confirmedUsableWithoutExpiry = confirmedUsableWithoutExpiry,
        locationId = locationId,
    )

/** Maps the receiver to its local persistence representation. */
fun MealPlanSelection.toEntity() = MealPlanEntity(recipeId, portions)

/** Maps the receiver to the corresponding domain model. */
fun MealPlanEntity.toDomain() = MealPlanSelection(recipeId, portions)

/** Maps the receiver to its local persistence representation. */
fun ShoppingItem.toEntity() = ShoppingItemEntity(id, name, quantity.toPlainString(), unit.name, source.name, checked, productId)

/** Maps the receiver to the corresponding domain model. */
fun ShoppingItemEntity.toDomain() =
    ShoppingItem(id, name, BigDecimal(quantity), MeasurementUnit.valueOf(unit), ShoppingSource.valueOf(source), checked, productId)
