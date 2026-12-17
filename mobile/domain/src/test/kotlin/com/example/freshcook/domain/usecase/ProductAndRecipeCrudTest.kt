package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.repository.ProductStockWriter
import com.example.freshcook.domain.testutil.FakeRecipeRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

/** Regression tests for product and recipe crud. */
class ProductAndRecipeCrudTest {
    private val stockEntry =
        StockEntry(
            Product("p1", "Молоко", categoryId = "local:dairy"),
            StockBatch("b1", "p1", BigDecimal.ONE, MeasurementUnit.LITER, null, "fridge", true),
        )

    /** Test case: edit stock validates and keeps identifiers. */
    @Test fun editStockValidatesAndKeepsIdentifiers() =
        runBlocking {
            var received: StockEntry? = null
            val writer =
                object : ProductStockWriter {
                    /** Implements create for the test double without production services. */
                    override suspend fun create(
                        product: Product,
                        batch: StockBatch,
                    ): DomainResult<Unit> = DomainResult.Success(Unit)

                    /** Implements update for the test double without production services. */
                    override suspend fun update(
                        product: Product,
                        batch: StockBatch,
                    ): DomainResult<Unit> {
                        received = StockEntry(product, batch)
                        return DomainResult.Success(Unit)
                    }

                    /** Implements delete for the test double without production services. */
                    override suspend fun delete(batchId: String): DomainResult<Unit> = DomainResult.Success(Unit)
                }
            val edit = EditProductStockUseCase(writer, ValidateProductInputUseCase())
            assertTrue(
                edit(stockEntry, "Кефир", "2", MeasurementUnit.LITER, "fridge", "", true, "local:dairy")
                    is DomainResult.Success,
            )
            assertEquals("p1", received?.product?.id)
            assertEquals("b1", received?.batch?.id)
            assertEquals("Кефир", received?.product?.name)
            assertEquals(BigDecimal("2"), received?.batch?.quantity)
            assertTrue(
                edit(stockEntry, "", "0", MeasurementUnit.PIECE, "fridge", "", true, null)
                    is DomainResult.Failure,
            )
        }

    /** Test case: barcode can be added changed and removed without changing product id. */
    @Test fun barcodeCanBeAddedChangedAndRemovedWithoutChangingProductId() =
        runBlocking {
            var received = stockEntry
            var writes = 0
            val writer =
                object : ProductStockWriter {
                    /** Implements create for the test double without production services. */
                    override suspend fun create(
                        product: Product,
                        batch: StockBatch,
                    ): DomainResult<Unit> = DomainResult.Success(Unit)

                    /** Implements update for the test double without production services. */
                    override suspend fun update(
                        product: Product,
                        batch: StockBatch,
                    ): DomainResult<Unit> {
                        received = StockEntry(product, batch)
                        writes++
                        return DomainResult.Success(Unit)
                    }

                    /** Implements delete for the test double without production services. */
                    override suspend fun delete(batchId: String): DomainResult<Unit> = DomainResult.Success(Unit)
                }
            val edit = EditProductStockUseCase(writer, ValidateProductInputUseCase())

            suspend fun save(code: String): DomainResult<Unit> =
                edit(received, "Молоко", "1", MeasurementUnit.LITER, "fridge", "", true, "local:dairy", code)

            for (code in listOf("3017620422003", "12345670", "")) {
                assertTrue(save(code) is DomainResult.Success)
                assertEquals(code.takeIf { it.isNotEmpty() }, received.product.gtin)
                assertEquals("p1", received.product.id)
                assertEquals("b1", received.batch.id)
            }
            val invalid = save("12345678")
            assertTrue(invalid is DomainResult.Failure && invalid.error is DomainError.InvalidInput)
            assertEquals(3, writes)
        }

    /** Test case: editing own recipe preserves id. */
    @Test fun editingOwnRecipePreservesId() =
        runBlocking {
            val repository = FakeRecipeRepository()
            val create = CreatePersonalRecipeUseCase(repository)
            val input =
                PersonalRecipeInput(
                    title = "Салат",
                    servings = "2",
                    ingredients = listOf(PersonalRecipeIngredientInput("Помидор", "1", MeasurementUnit.PIECE)),
                    steps = listOf("Нарезать овощи"),
                )
            val first = (create(input) as DomainResult.Success<com.example.freshcook.domain.model.Recipe>).value
            val updated =
                (
                    create(input.copy(title = "Новый салат", recipeId = first.id))
                        as DomainResult.Success<com.example.freshcook.domain.model.Recipe>
                ).value
            assertEquals(first.id, updated.id)
            assertEquals("Новый салат", repository.cache.getValue(first.id).title)
        }

    /** Test case: catalog recipe cannot be deleted. */
    @Test fun catalogRecipeCannotBeDeleted() =
        runBlocking {
            val result = DeletePersonalRecipeUseCase(FakeRecipeRepository())("123")
            assertTrue(result is DomainResult.Failure && result.error is DomainError.InvalidInput)
        }
}
