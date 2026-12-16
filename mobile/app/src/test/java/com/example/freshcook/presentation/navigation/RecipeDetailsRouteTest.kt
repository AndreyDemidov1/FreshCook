package com.example.freshcook.presentation.navigation

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

/** Regression tests for recipe details route. */
class RecipeDetailsRouteTest {
    /** Test case: serializable route retains recipe id. */
    @Test
    fun serializableRouteRetainsRecipeId() {
        val route = RecipeDetailsRoute("recipe:id/123 with spaces")
        val restored = Json.decodeFromString<RecipeDetailsRoute>(Json.encodeToString(route))
        assertEquals(route, restored)
    }
}
