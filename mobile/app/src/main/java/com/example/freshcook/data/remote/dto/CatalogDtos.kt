package com.example.freshcook.data.remote.dto

import kotlinx.serialization.Serializable

/** Контракты соответствуют backend/openapi.yaml; это DTO, не UI-модели. */
@Serializable
data class ProductLookupDto(
    val barcode: String,
    val name: String? = null,
    val brand: String? = null,
    val categories: List<String> = emptyList(),
    val imageUrl: String? = null,
    val source: String = "openfoodfacts",
)

@Serializable
data class RecipeSummaryDto(
    val id: String,
    val name: String,
    val category: String? = null,
    val area: String? = null,
    val imageUrl: String? = null,
    val source: String = "themealdb",
)

@Serializable
data class RecipeSummaryListDto(
    val items: List<RecipeSummaryDto>,
)

@Serializable
data class RecipeIngredientDto(
    val name: String,
    val measureText: String = "",
    val quantity: Double? = null,
    val unit: String? = null,
)

@Serializable
data class RecipeDetailDto(
    val id: String,
    val name: String,
    val category: String? = null,
    val area: String? = null,
    val instructions: String? = null,
    val imageUrl: String? = null,
    val ingredients: List<RecipeIngredientDto> = emptyList(),
    val source: String = "themealdb",
)

@Serializable
data class ApiErrorDto(
    val error: ErrorDetailsDto,
)

@Serializable
data class ErrorDetailsDto(
    val code: String? = null,
    val message: String? = null,
    val requestId: String? = null,
)
