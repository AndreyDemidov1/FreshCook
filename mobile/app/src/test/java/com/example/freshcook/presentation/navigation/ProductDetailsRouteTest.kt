package com.example.freshcook.presentation.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class ProductDetailsRouteTest {
    @Test
    fun productDetailNavigationCarriesBatchIdRatherThanWholeEntity() {
        val route = ProductDetailsRoute(batchId = "batch-23")
        assertEquals("batch-23", route.batchId)
    }
}
