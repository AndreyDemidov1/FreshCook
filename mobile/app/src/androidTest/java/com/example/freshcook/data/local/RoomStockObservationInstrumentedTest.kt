package com.example.freshcook.data.local

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.freshcook.data.local.db.FreshCookDatabase
import com.example.freshcook.data.local.repository.RoomProductRepository
import com.example.freshcook.data.local.repository.RoomStockRepository
import com.example.freshcook.data.remote.RemoteCatalogDataSource
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.StockBatch
import io.mockk.mockk
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.math.BigDecimal

/** Regression tests for room stock observation instrumented. */
@RunWith(AndroidJUnit4::class)
class RoomStockObservationInstrumentedTest {
    private lateinit var db: FreshCookDatabase

    /** Initializes the room stock observation instrumented test fixture. */
    @Before fun init() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db =
            Room
                .inMemoryDatabaseBuilder(context, FreshCookDatabase::class.java)
                .setDriver(BundledSQLiteDriver())
                .build()
    }

    /** Releases resources created for the test. */
    @After fun close() {
        db.close()
    }

    /** Test case: observes product name updates without changing stock batch. */
    @Test fun observesProductNameUpdatesWithoutChangingStockBatch() =
        runBlocking {
            val products = RoomProductRepository(db.products(), mockk<RemoteCatalogDataSource>())
            val stock = RoomStockRepository(db, db.stock(), db.products())
            products.saveProduct(Product("milk", "Молоко"))
            stock.addBatch(StockBatch("b1", "milk", BigDecimal.ONE, MeasurementUnit.LITER, null, "fridge"))

            val changed =
                async(start = CoroutineStart.UNDISPATCHED) {
                    withTimeout(5_000) { stock.observeEntries().first { rows -> rows.firstOrNull()?.product?.name == "Молоко 2" } }
                }
            products.saveProduct(Product("milk", "Молоко 2"))
            assertEquals(
                "Молоко 2",
                changed
                    .await()
                    .single()
                    .product.name,
            )
        }
}
