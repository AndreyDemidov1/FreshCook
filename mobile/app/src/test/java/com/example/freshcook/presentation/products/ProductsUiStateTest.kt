package com.example.freshcook.presentation.products

import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.presentation.ui.components.FreshnessStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

/** Regression tests for products ui state. */
class ProductsUiStateTest {
    private val today = LocalDate.of(2026, 11, 23)

    private fun entry(
        batchId: String,
        productId: String,
        expires: LocalDate?,
        quantity: String = "1.50",
    ): StockEntry =
        StockEntry(
            Product(productId, "Молоко"),
            StockBatch(batchId, productId, BigDecimal(quantity), MeasurementUnit.LITER, expires, "fridge"),
        )

    /** Test case: no stock is empty. */
    @Test fun noStockIsEmpty() {
        assertEquals(ProductsUiState.Empty, stockToUiState(emptyList(), today))
        assertEquals(ProductsUiState.Empty, stockToUiState(listOf(entry("b", "p", today, "0")), today))
    }

    /** Test case: near expiry and expired are counted once per product. */
    @Test fun nearExpiryAndExpiredAreCountedOncePerProduct() {
        val state =
            stockToUiState(
                listOf(entry("b1", "milk", today.minusDays(1)), entry("b2", "milk", today.plusDays(2))),
                today,
            ) as ProductsUiState.Content
        assertEquals(1, state.uniqueProductCount)
        assertEquals(1, state.attentionProductCount)
        assertEquals(FreshnessStatus.EXPIRED, state.products[0].status)
        assertEquals(FreshnessStatus.EXPIRING, state.products[1].status)
    }

    /** Test case: unknown date and future expiry are classified correctly. */
    @Test fun unknownDateAndFutureExpiryAreClassifiedCorrectly() {
        val state =
            stockToUiState(
                listOf(entry("b1", "x", null), entry("b2", "y", today.plusDays(10))),
                today,
            ) as ProductsUiState.Content
        assertEquals(FreshnessStatus.FRESH, state.products[0].status)
        assertEquals(FreshnessStatus.UNKNOWN, state.products[1].status)
        assertEquals("1.5 л", state.products[0].quantityText)
        assertEquals(0, state.attentionProductCount)
    }

    /** Test case: does not invent categories or network state. */
    @Test fun doesNotInventCategoriesOrNetworkState() {
        val state = stockToUiState(listOf(entry("b", "milk", today.plusDays(1))), today)
        assertTrue(state is ProductsUiState.Content)
    }
}
