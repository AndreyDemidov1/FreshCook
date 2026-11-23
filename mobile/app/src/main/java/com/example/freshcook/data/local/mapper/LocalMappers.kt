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

fun Product.toEntity() = ProductEntity(id, name, categoryId, gtin, imageUrl, customImageUri)

fun ProductEntity.toDomain() = Product(id, name, categoryId, gtin, imageUrl, customImageUri)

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

fun MealPlanSelection.toEntity() = MealPlanEntity(recipeId, portions)

fun MealPlanEntity.toDomain() = MealPlanSelection(recipeId, portions)

fun ShoppingItem.toEntity() = ShoppingItemEntity(id, name, quantity.toPlainString(), unit.name, source.name, checked, productId)

fun ShoppingItemEntity.toDomain() =
    ShoppingItem(id, name, BigDecimal(quantity), MeasurementUnit.valueOf(unit), ShoppingSource.valueOf(source), checked, productId)
