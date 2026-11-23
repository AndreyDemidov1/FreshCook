package com.example.freshcook.data.local.mapper

import com.example.freshcook.data.local.db.RecipeEntity
import com.example.freshcook.data.local.db.RecipeSearchEntity
import com.example.freshcook.domain.model.CatalogRecipeSummary
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.model.RecipeIngredient
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.math.BigDecimal

@Serializable
private data class StoredIngredient(
    val name: String,
    val quantity: String?,
    val unit: String,
    val productId: String?,
    val originalMeasureText: String?,
)

@Serializable
private data class StoredSummary(
    val id: String,
    val title: String,
    val imageUrl: String?,
)

fun Recipe.toEntity(json: Json): RecipeEntity =
    RecipeEntity(
        id = id,
        title = title,
        baseServings = baseServings,
        ingredientsJson =
            json.encodeToString(
                ingredients.map {
                    StoredIngredient(it.name, it.quantity?.toPlainString(), it.unit.name, it.productId, it.originalMeasureText)
                },
            ),
        stepsJson = json.encodeToString(steps),
        imageUrl = imageUrl,
    )

fun RecipeEntity.toDomain(json: Json): Recipe =
    Recipe(
        id = id,
        title = title,
        baseServings = baseServings,
        ingredients =
            json.decodeFromString<List<StoredIngredient>>(ingredientsJson).map {
                RecipeIngredient(
                    name = it.name,
                    quantity = it.quantity?.let(::BigDecimal),
                    unit = MeasurementUnit.valueOf(it.unit),
                    productId = it.productId,
                    originalMeasureText = it.originalMeasureText,
                )
            },
        steps = json.decodeFromString<List<String>>(stepsJson),
        imageUrl = imageUrl,
    )

fun List<CatalogRecipeSummary>.toSearchCache(
    query: String,
    nowMillis: Long,
    json: Json,
): RecipeSearchEntity =
    RecipeSearchEntity(
        query = query,
        summariesJson = json.encodeToString(map { StoredSummary(it.id, it.title, it.imageUrl) }),
        updatedAtEpochMillis = nowMillis,
    )

fun RecipeSearchEntity.toSummaries(json: Json): List<CatalogRecipeSummary> =
    json.decodeFromString<List<StoredSummary>>(summariesJson).map {
        CatalogRecipeSummary(it.id, it.title, it.imageUrl)
    }
