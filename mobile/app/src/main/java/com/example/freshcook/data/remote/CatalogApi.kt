package com.example.freshcook.data.remote

import com.example.freshcook.data.remote.dto.ProductLookupDto
import com.example.freshcook.data.remote.dto.RecipeDetailDto
import com.example.freshcook.data.remote.dto.RecipeSummaryListDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/** Наш серверный прокси; ключи Open Food Facts/TheMealDB не требуются клиенту. */
interface CatalogApi {
    /** Looks up product information by GTIN. */
    @GET("functions/v1/products-lookup")
    suspend fun findProduct(
        @Query("gtin") gtin: String,
    ): Response<ProductLookupDto>

    /** Searches the recipe catalog using the supplied query. */
    @GET("functions/v1/recipes-search")
    suspend fun searchRecipes(
        @Query("query") query: String,
    ): Response<RecipeSummaryListDto>

    /** Loads details for the specified recipe. */
    @GET("functions/v1/recipe-details")
    suspend fun recipeDetails(
        @Query("id") id: String,
    ): Response<RecipeDetailDto>

    /** Searches recipes using an ingredient as the query. */
    @GET("functions/v1/recipes-by-ingredient")
    suspend fun recipesByIngredient(
        @Query("ingredient") ingredient: String,
    ): Response<RecipeSummaryListDto>
}
