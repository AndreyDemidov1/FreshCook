package com.example.freshcook.presentation.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

/** Regression tests for product details route. */
class ProductDetailsRouteTest {
    /** Test case: product detail navigation carries batch id rather than whole entity. */
    @Test
    fun productDetailNavigationCarriesBatchIdRatherThanWholeEntity() {
        val route = ProductDetailsRoute(batchId = "batch-23")
        assertEquals("batch-23", route.batchId)
    }
}
