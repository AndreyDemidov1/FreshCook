package com.example.freshcook.data.local

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.freshcook.data.local.db.FreshCookDatabase
import com.example.freshcook.data.local.repository.RoomMealPlanRepository
import com.example.freshcook.data.local.repository.RoomProductRepository
import com.example.freshcook.data.local.repository.RoomShoppingRepository
import com.example.freshcook.data.local.repository.RoomStockRepository
import com.example.freshcook.data.remote.RemoteCatalogDataSource
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.BatchDeduction
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.ShoppingItem
import com.example.freshcook.domain.model.ShoppingSource
import com.example.freshcook.domain.model.StockBatch
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.math.BigDecimal

/** Regression tests for room repository instrumented. */
@RunWith(AndroidJUnit4::class)
class RoomRepositoryInstrumentedTest {
    private lateinit var db: FreshCookDatabase

    /** Initializes the room repository instrumented test fixture. */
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

    /** Test case: product stock and manual items remain available offline. */
    @Test fun productStockAndManualItemsRemainAvailableOffline() =
        runBlocking {
            val products = RoomProductRepository(db.products(), mockk<RemoteCatalogDataSource>())
            val stock = RoomStockRepository(db, db.stock(), db.products())
            val shopping = RoomShoppingRepository(db, db.shopping())
            assertTrue(products.saveProduct(Product("p", "Мука", gtin = "12345678")) is DomainResult.Success)
            assertTrue(
                stock.addBatch(StockBatch("b", "p", BigDecimal("3"), MeasurementUnit.KILOGRAM, null, "pantry", true))
                    is DomainResult.Success,
            )
            assertTrue(
                shopping.saveManualItem(
                    ShoppingItem(
                        "manual",
                        "Молоко",
                        BigDecimal.ONE,
                        MeasurementUnit.LITER,
                        ShoppingSource.MANUAL,
                    ),
                ) is DomainResult.Success,
            )
            assertEquals("Мука", products.findLocalByGtin("12345678")?.name)
            assertEquals(1, stock.getEntries().size)
            assertEquals(1, shopping.getItems().size)
        }

    /** Test case: replacing generated does not remove manual or overwrite its id. */
    @Test fun replacingGeneratedDoesNotRemoveManualOrOverwriteItsId() =
        runBlocking {
            val shopping = RoomShoppingRepository(db, db.shopping())
            val manual = ShoppingItem("manual", "Масло", BigDecimal.ONE, MeasurementUnit.PIECE, ShoppingSource.MANUAL)
            val generated =
                ShoppingItem(
                    "generated",
                    "Соль",
                    BigDecimal("25"),
                    MeasurementUnit.GRAM,
                    ShoppingSource.GENERATED,
                )
            shopping.saveManualItem(manual)
            shopping.replaceGeneratedItems(listOf(generated))
            val conflict = shopping.replaceGeneratedItems(listOf(generated.copy(id = "manual")))
            assertTrue(conflict is DomainResult.Failure)
            assertEquals(2, shopping.getItems().size)
            shopping.replaceGeneratedItems(emptyList())
            assertEquals(listOf(manual), shopping.getItems())
        }

    /** Test case: atomic deduction does not partially update when second batch is insufficient. */
    @Test fun atomicDeductionDoesNotPartiallyUpdateWhenSecondBatchIsInsufficient() =
        runBlocking {
            val products = RoomProductRepository(db.products(), mockk<RemoteCatalogDataSource>())
            val stock = RoomStockRepository(db, db.stock(), db.products())
            products.saveProduct(Product("p", "Мука"))
            stock.addBatch(StockBatch("a", "p", BigDecimal("5"), MeasurementUnit.GRAM, null, "pantry"))
            stock.addBatch(StockBatch("b", "p", BigDecimal("2"), MeasurementUnit.GRAM, null, "pantry"))
            val result =
                stock.deductAtomically(
                    listOf(
                        BatchDeduction("a", BigDecimal.ONE),
                        BatchDeduction("b", BigDecimal("3")),
                    ),
                )
            assertTrue(result is DomainResult.Failure)
            assertEquals(BigDecimal("5"), stock.getBatch("a")?.quantity)
            assertEquals(BigDecimal("2"), stock.getBatch("b")?.quantity)
            val success =
                stock.deductAtomically(
                    listOf(
                        BatchDeduction("a", BigDecimal.ONE),
                        BatchDeduction("b", BigDecimal.ONE),
                    ),
                )
            assertTrue(success is DomainResult.Success)
            assertEquals(BigDecimal("4"), stock.getBatch("a")?.quantity)
            assertEquals(BigDecimal("1"), stock.getBatch("b")?.quantity)
        }

    /** Test case: meal plan upsert persists new portions and emits single selection. */
    @Test fun mealPlanUpsertPersistsNewPortionsAndEmitsSingleSelection() =
        runBlocking {
            val plan = RoomMealPlanRepository(db.mealPlan())
            assertTrue(plan.saveSelection(MealPlanSelection("recipe", 1)) is DomainResult.Success)
            assertTrue(plan.saveSelection(MealPlanSelection("recipe", 5)) is DomainResult.Success)
            val expected = listOf(MealPlanSelection("recipe", 5))
            assertEquals(expected, plan.getSelections())
            assertEquals(expected, plan.observeSelections().first())
        }

    /** Test case: generated shopping check persists in room. */
    @Test fun generatedShoppingCheckPersistsInRoom() =
        runBlocking {
            val shopping = RoomShoppingRepository(db, db.shopping())
            val item = ShoppingItem("generated-salt", "Соль", BigDecimal("20"), MeasurementUnit.GRAM, ShoppingSource.GENERATED)
            assertTrue(shopping.replaceGeneratedItems(listOf(item)) is DomainResult.Success)
            assertTrue(shopping.setGeneratedChecked(item.id, true) is DomainResult.Success)
            assertTrue(shopping.getItems().single().checked)
            assertTrue(shopping.setGeneratedChecked("unknown", true) is DomainResult.Failure)
        }
}
