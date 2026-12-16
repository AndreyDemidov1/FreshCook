package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.common.expandedUpcE
import com.example.freshcook.domain.common.scannedProductGtin
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.repository.ProductStockWriter
import com.example.freshcook.domain.testutil.FakeRecipeRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression tests for barcode and photo use cases. */
class BarcodeAndPhotoUseCasesTest {
    /** Test case: recognizes product codes without opening urls. */
    @Test fun recognizesProductCodesWithoutOpeningUrls() {
        assertEquals("3017620422003", scannedProductGtin("3017620422003"))
        assertEquals("12345670", scannedProductGtin("12345670"))
        assertEquals("03017620422003", scannedProductGtin("https://id.gs1.org/01/03017620422003"))
        assertEquals("03017620422003", scannedProductGtin("]d2010301762042200317261231"))
        assertEquals("03017620422003", scannedProductGtin("(01)03017620422003(17)261231"))
        assertNull(scannedProductGtin("https://example.com"))
        assertNull(scannedProductGtin("https://example.com/01/03017620422004"))
        assertNull(scannedProductGtin("12345678"))
        assertNull(scannedProductGtin(""))
        assertEquals("042100005264", expandedUpcE("04252614"))
        assertNull(expandedUpcE("04252615"))
    }

    /** Test case: product photo can be created replaced and removed. */
    @Test fun productPhotoCanBeCreatedReplacedAndRemoved() =
        runBlocking {
            var entry: StockEntry? = null
            val writer =
                object : ProductStockWriter {
                    /** Implements create for the test double without production services. */
                    override suspend fun create(
                        product: Product,
                        batch: StockBatch,
                    ): DomainResult<Unit> {
                        entry = StockEntry(product, batch)
                        return DomainResult.Success(Unit)
                    }

                    /** Implements update for the test double without production services. */
                    override suspend fun update(
                        product: Product,
                        batch: StockBatch,
                    ): DomainResult<Unit> = create(product, batch)

                    /** Implements delete for the test double without production services. */
                    override suspend fun delete(batchId: String): DomainResult<Unit> = DomainResult.Success(Unit)
                }
            val first = "file:///private/one.jpg"
            val second = "file:///private/two.jpg"
            val validator = ValidateProductInputUseCase()
            val create = CreateProductWithStockUseCase(writer, validator)
            val edit = EditProductStockUseCase(writer, validator)
            val createResult =
                create(
                    "Молоко",
                    "1",
                    MeasurementUnit.LITER,
                    "fridge",
                    "",
                    confirmedWithoutExpiry = true,
                    customImageUri = first,
                )
            assertTrue(createResult is DomainResult.Success)
            val created = requireNotNull(entry)
            assertEquals(first, created.product.customImageUri)
            val changeResult =
                edit(
                    created,
                    "Молоко",
                    "2",
                    MeasurementUnit.LITER,
                    "fridge",
                    "",
                    true,
                    null,
                    customImageUri = second,
                )
            assertTrue(changeResult is DomainResult.Success)
            val changed = requireNotNull(entry)
            assertEquals(second, changed.product.customImageUri)
            assertEquals(created.product.id, changed.product.id)
            assertEquals(created.batch.id, changed.batch.id)
            val removeResult =
                edit(
                    changed,
                    "Молоко",
                    "2",
                    MeasurementUnit.LITER,
                    "fridge",
                    "",
                    true,
                    null,
                    customImageUri = null,
                )
            assertTrue(removeResult is DomainResult.Success)
            assertNull(entry?.product?.customImageUri)
            val current = requireNotNull(entry)
            val catalog =
                current.copy(
                    product =
                        current.product.copy(
                            imageUrl = "https://example.com/product.jpg",
                            customImageUri = first,
                        ),
                )
            val result =
                edit(
                    catalog,
                    "Молоко",
                    "2",
                    MeasurementUnit.LITER,
                    "fridge",
                    "",
                    true,
                    null,
                    customImageUri = null,
                )
            assertTrue(result is DomainResult.Success)
            assertEquals(catalog.product.imageUrl, entry?.product?.imageUrl)
            assertNull(entry?.product?.customImageUri)
        }

    /** Test case: personal recipe photo can be changed without replacing recipe. */
    @Test fun personalRecipePhotoCanBeChangedWithoutReplacingRecipe() =
        runBlocking {
            val repository = FakeRecipeRepository()
            val save = CreatePersonalRecipeUseCase(repository)
            val input =
                PersonalRecipeInput(
                    "Салат",
                    "2",
                    listOf(
                        PersonalRecipeIngredientInput(
                            "Томат",
                            "1",
                            MeasurementUnit.PIECE,
                        ),
                    ),
                    listOf("Нарезать"),
                    "file:///private/one.jpg",
                )
            val created = (save(input) as DomainResult.Success).value
            val updatedInput = input.copy(recipeId = created.id, imageUri = "file:///private/two.jpg")
            val changed = (save(updatedInput) as DomainResult.Success).value
            assertEquals(created.id, changed.id)
            assertEquals("file:///private/two.jpg", changed.imageUrl)
            val removed = (save(input.copy(recipeId = created.id, imageUri = null)) as DomainResult.Success).value
            assertEquals(created.id, removed.id)
            assertNull(repository.cache.getValue(created.id).imageUrl)
        }
}
