package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.testutil.FakeStockRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

/** Regression tests for observe stock entries use case. */
class ObserveStockEntriesUseCaseTest {
    /** Test case: reads stock from domain contract. */
    @Test fun readsStockFromDomainContract() =
        runBlocking {
            val repository = FakeStockRepository()
            val stock =
                StockEntry(
                    Product("milk", "Молоко"),
                    StockBatch("batch-1", "milk", BigDecimal.ONE, MeasurementUnit.LITER, null, "fridge"),
                )
            repository.entriesStream.value = listOf(stock)
            assertEquals(listOf(stock), ObserveStockEntriesUseCase(repository)().first())
        }
}
