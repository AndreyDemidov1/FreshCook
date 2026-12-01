package com.example.freshcook.domain.testutil

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.BatchDeduction
import com.example.freshcook.domain.model.CatalogRecipeSummary
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.model.ShoppingItem
import com.example.freshcook.domain.model.ShoppingSource
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.repository.MealPlanRepository
import com.example.freshcook.domain.repository.ProductRepository
import com.example.freshcook.domain.repository.RecipeRepository
import com.example.freshcook.domain.repository.ShoppingRepository
import com.example.freshcook.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

internal class FakeProductRepository : ProductRepository {
    val products = mutableMapOf<String, Product>()
    var remote: DomainResult<Product?> = DomainResult.Success(null)
    var remoteCalls = 0
    var saveCalls = 0

    override suspend fun findLocalByGtin(gtin: String): Product? = products.values.firstOrNull { it.gtin == gtin }

    override suspend fun fetchRemoteByGtin(gtin: String): DomainResult<Product?> {
        remoteCalls++
        return remote
    }

    override suspend fun getProduct(id: String): Product? = products[id]

    override suspend fun saveProduct(product: Product): DomainResult<Unit> {
        products[product.id] = product
        saveCalls++
        return DomainResult.Success(Unit)
    }
}

internal class FakeStockRepository : StockRepository {
    val batches = mutableMapOf<String, StockBatch>()
    val products = mutableMapOf<String, Product>()

    override fun observeBatches(): Flow<List<StockBatch>> = flowOf(batches.values.toList())

    val entriesStream = MutableStateFlow<List<StockEntry>>(emptyList())

    override fun observeEntries(): Flow<List<StockEntry>> = entriesStream

    override suspend fun getBatches(): List<StockBatch> = batches.values.toList()

    override suspend fun getEntries(): List<StockEntry> =
        batches.values.mapNotNull { b ->
            products[b.productId]?.let { StockEntry(it, b) }
        }

    override suspend fun getBatch(id: String): StockBatch? = batches[id]

    override suspend fun addBatch(batch: StockBatch): DomainResult<Unit> {
        batches[batch.id] = batch
        return DomainResult.Success(Unit)
    }

    override suspend fun updateBatch(batch: StockBatch): DomainResult<Unit> {
        batches[batch.id] = batch
        return DomainResult.Success(Unit)
    }

    override suspend fun deleteBatch(id: String): DomainResult<Unit> {
        batches.remove(id)
        return DomainResult.Success(Unit)
    }

    override suspend fun deductAtomically(deductions: List<BatchDeduction>): DomainResult<Unit> {
        // Никаких частичных изменений при недостатке остатка.
        if (deductions.any { d -> batches[d.batchId]?.quantity?.let { it < d.quantity } ?: true }) {
            return DomainResult.Failure(DomainError.Conflict("Недостаточно запасов"))
        }
        deductions.forEach { d ->
            batches[d.batchId] =
                requireNotNull(batches[d.batchId]).copy(
                    quantity = requireNotNull(batches[d.batchId]).quantity - d.quantity,
                )
        }
        return DomainResult.Success(Unit)
    }
}

internal class FakeRecipeRepository : RecipeRepository {
    val recipes = mutableMapOf<String, Recipe>()
    val cache = mutableMapOf<String, Recipe>()
    var searchResult: DomainResult<List<CatalogRecipeSummary>>? = null
    var candidatesResult: DomainResult<List<Recipe>>? = null

    override suspend fun searchRecipes(query: String): DomainResult<List<CatalogRecipeSummary>> =
        searchResult
            ?: DomainResult.Success(
                recipes.values
                    .filter { it.title.contains(query, ignoreCase = true) }
                    .map { CatalogRecipeSummary(it.id, it.title, it.imageUrl) },
            )

    override suspend fun getDetails(recipeId: String): DomainResult<Recipe?> = DomainResult.Success(recipes[recipeId] ?: cache[recipeId])

    override suspend fun getRecommendationCandidates(): DomainResult<List<Recipe>> =
        candidatesResult
            ?: DomainResult.Success(recipes.values.toList())

    override suspend fun cacheViewed(recipe: Recipe): DomainResult<Unit> {
        cache[recipe.id] = recipe
        return DomainResult.Success(Unit)
    }

    override suspend fun deletePersonal(recipeId: String): DomainResult<Unit> {
        if (recipes.remove(recipeId) == null && cache.remove(recipeId) == null) {
            return DomainResult.Failure(DomainError.NotFound("Recipe", recipeId))
        }
        return DomainResult.Success(Unit)
    }
}

internal class FakeMealPlanRepository : MealPlanRepository {
    val selections = mutableListOf<MealPlanSelection>()

    override fun observeSelections(): Flow<List<MealPlanSelection>> = flowOf(selections.toList())

    override suspend fun getSelections(): List<MealPlanSelection> = selections.toList()

    override suspend fun saveSelection(selection: MealPlanSelection): DomainResult<Unit> {
        selections.removeAll { it.recipeId == selection.recipeId }
        selections += selection
        return DomainResult.Success(Unit)
    }

    override suspend fun setPortions(
        recipeId: String,
        portions: Int,
    ): DomainResult<Unit> {
        val index = selections.indexOfFirst { it.recipeId == recipeId }
        if (index == -1) return DomainResult.Failure(DomainError.NotFound("MealPlanSelection", recipeId))
        selections[index] = selections[index].copy(portions = portions)
        return DomainResult.Success(Unit)
    }

    override suspend fun removeSelection(recipeId: String): DomainResult<Unit> {
        selections.removeAll { it.recipeId == recipeId }
        return DomainResult.Success(Unit)
    }
}

internal class FakeShoppingRepository : ShoppingRepository {
    val items = mutableListOf<ShoppingItem>()

    override fun observeItems(): Flow<List<ShoppingItem>> = flowOf(items.toList())

    override suspend fun getItems(): List<ShoppingItem> = items.toList()

    override suspend fun replaceGeneratedItems(items: List<ShoppingItem>): DomainResult<Unit> {
        require(items.all { it.source == ShoppingSource.GENERATED })
        this.items.removeAll { it.source == ShoppingSource.GENERATED }
        this.items.addAll(items)
        return DomainResult.Success(Unit)
    }

    override suspend fun saveManualItem(item: ShoppingItem): DomainResult<Unit> {
        require(item.source == ShoppingSource.MANUAL)
        items.removeAll { it.id == item.id && it.source == ShoppingSource.MANUAL }
        items.add(item)
        return DomainResult.Success(Unit)
    }

    override suspend fun deleteManualItem(id: String): DomainResult<Unit> {
        items.removeAll { it.id == id && it.source == ShoppingSource.MANUAL }
        return DomainResult.Success(Unit)
    }

    override suspend fun setManualChecked(
        id: String,
        checked: Boolean,
    ): DomainResult<Unit> {
        items.replaceAll { if (it.id == id && it.source == ShoppingSource.MANUAL) it.copy(checked = checked) else it }
        return DomainResult.Success(Unit)
    }

    override suspend fun setGeneratedChecked(
        id: String,
        checked: Boolean,
    ): DomainResult<Unit> {
        items.replaceAll { if (it.id == id && it.source == ShoppingSource.GENERATED) it.copy(checked = checked) else it }
        return DomainResult.Success(Unit)
    }
}
