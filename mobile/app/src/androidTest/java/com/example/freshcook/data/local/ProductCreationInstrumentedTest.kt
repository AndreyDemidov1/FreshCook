package com.example.freshcook.data.local

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.freshcook.data.local.db.FreshCookDatabase
import com.example.freshcook.data.local.repository.RoomProductStockWriter
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.StockBatch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.math.BigDecimal

/** Regression tests for product creation instrumented. */
@RunWith(AndroidJUnit4::class)
class ProductCreationInstrumentedTest {
    private lateinit var db: FreshCookDatabase

    /** Initializes the product creation instrumented test fixture. */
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

    /** Test case: saves product and batch together. */
    @Test fun savesProductAndBatchTogether() =
        runBlocking {
            val writer = RoomProductStockWriter(db, db.products(), db.stock())
            val result =
                writer.create(
                    Product("p1", "Молоко"),
                    StockBatch("b1", "p1", BigDecimal("1.5"), MeasurementUnit.LITER, null, "fridge", true),
                )
            assertTrue(result is DomainResult.Success)
            assertEquals("Молоко", db.products().getById("p1")?.name)
            assertEquals("1.5", db.stock().getById("b1")?.quantity)
        }

    /** Test case: repeated barcode creates another batch without duplicate product. */
    @Test fun repeatedBarcodeCreatesAnotherBatchWithoutDuplicateProduct() =
        runBlocking {
            val writer = RoomProductStockWriter(db, db.products(), db.stock())
            val gtin = "4601234567893"
            val first =
                writer.create(
                    Product("p1", "Молоко", gtin = gtin),
                    StockBatch("b1", "p1", BigDecimal("1"), MeasurementUnit.LITER, null, "fridge", true),
                )
            val second =
                writer.create(
                    Product("p2", "Молоко", gtin = gtin),
                    StockBatch("b2", "p2", BigDecimal("2"), MeasurementUnit.LITER, null, "fridge", true),
                )
            assertTrue(first is DomainResult.Success)
            assertTrue(second is DomainResult.Success)
            assertEquals("p1", db.products().getByGtin(gtin)?.id)
            assertEquals("p1", db.stock().getById("b2")?.productId)
            assertEquals(2, db.stock().getAll().size)
        }

    /** Test case: transaction does not save invalid pair. */
    @Test fun transactionDoesNotSaveInvalidPair() =
        runBlocking {
            val writer = RoomProductStockWriter(db, db.products(), db.stock())
            val result =
                writer.create(
                    Product("p1", "Молоко"),
                    StockBatch("b1", "other", BigDecimal.ONE, MeasurementUnit.PIECE, null, "fridge", true),
                )
            assertTrue(result is DomainResult.Failure)
            assertNull(db.products().getById("p1"))
            assertNull(db.stock().getById("b1"))
        }

    /** Test case: changing product and batch is atomic. */
    @Test fun changingProductAndBatchIsAtomic() =
        runBlocking {
            val writer = RoomProductStockWriter(db, db.products(), db.stock())
            writer.create(
                Product("p1", "Молоко"),
                StockBatch("b1", "p1", BigDecimal.ONE, MeasurementUnit.LITER, null, "fridge", true),
            )
            val updated =
                writer.update(
                    Product("p1", "Кефир"),
                    StockBatch("b1", "p1", BigDecimal("1.5"), MeasurementUnit.LITER, null, "fridge", true),
                )
            assertTrue(updated is DomainResult.Success)
            assertEquals("Кефир", db.products().getById("p1")?.name)
            assertEquals("1.5", db.stock().getById("b1")?.quantity)
        }

    /** Test case: barcode conflict does not change either product or batch. */
    @Test fun barcodeConflictDoesNotChangeEitherProductOrBatch() =
        runBlocking {
            val writer = RoomProductStockWriter(db, db.products(), db.stock())
            val first = Product("p1", "Молоко")
            val second = Product("p2", "Шоколад", gtin = "3017620422003")
            val batch = StockBatch("b1", "p1", BigDecimal.ONE, MeasurementUnit.LITER, null, "fridge", true)
            val secondBatch = batch.copy(id = "b2", productId = "p2")
            assertTrue(writer.create(first, batch) is DomainResult.Success)
            assertTrue(writer.create(second, secondBatch) is DomainResult.Success)

            val conflict = writer.update(first.copy(name = "Кефир", gtin = second.gtin), batch.copy(quantity = BigDecimal.TEN))
            assertTrue(conflict is DomainResult.Failure && (conflict.error as? DomainError.InvalidInput)?.field == "gtin")
            assertEquals("Молоко", db.products().getById("p1")?.name)
            assertEquals("1", db.stock().getById("b1")?.quantity)
            assertEquals("p2", db.products().getByGtin(requireNotNull(second.gtin))?.id)

            val gtin = "12345670"
            val changed = first.copy(gtin = gtin)
            assertTrue(writer.update(changed, batch) is DomainResult.Success)
            assertEquals("p1", db.products().getByGtin(gtin)?.id)
            // Повторное сохранение собственного GTIN не считается конфликтом.
            assertTrue(writer.update(changed, batch) is DomainResult.Success)
            assertTrue(writer.update(first, batch) is DomainResult.Success)
            assertNull(db.products().getByGtin(gtin))
            assertEquals("p1", db.stock().getById("b1")?.productId)
        }

    /** Test case: removing one batch keeps other batch and removes product only when last. */
    @Test fun removingOneBatchKeepsOtherBatchAndRemovesProductOnlyWhenLast() =
        runBlocking {
            val writer = RoomProductStockWriter(db, db.products(), db.stock())
            writer.create(
                Product("p1", "Молоко"),
                StockBatch("b1", "p1", BigDecimal.ONE, MeasurementUnit.LITER, null, "fridge", true),
            )
            writer.create(
                Product("p1", "Молоко"),
                StockBatch("b2", "p1", BigDecimal.ONE, MeasurementUnit.LITER, null, "fridge", true),
            )
            assertTrue(writer.delete("b1") is DomainResult.Success)
            assertNull(db.stock().getById("b1"))
            assertTrue(db.products().getById("p1") != null)
            assertTrue(writer.delete("b2") is DomainResult.Success)
            assertNull(db.stock().getById("b2"))
            assertNull(db.products().getById("p1"))
        }
}
