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

/** Test double for product repository operations. */
internal class FakeProductRepository : ProductRepository {
    val products = mutableMapOf<String, Product>()
    var remote: DomainResult<Product?> = DomainResult.Success(null)
    var remoteCalls = 0
    var saveCalls = 0

    /** Looks up a product by GTIN in local storage without a remote request. */
    override suspend fun findLocalByGtin(gtin: String): Product? = products.values.firstOrNull { it.gtin == gtin }

    /** Requests product information for a GTIN from the remote catalog. */
    override suspend fun fetchRemoteByGtin(gtin: String): DomainResult<Product?> {
        remoteCalls++
        return remote
    }

    /** Reads a product by identifier, returning null when absent. */
    override suspend fun getProduct(id: String): Product? = products[id]

    /** Persists product information. */
    override suspend fun saveProduct(product: Product): DomainResult<Unit> {
        products[product.id] = product
        saveCalls++
        return DomainResult.Success(Unit)
    }
}

/** Test double for stock repository operations. */
internal class FakeStockRepository : StockRepository {
    val batches = mutableMapOf<String, StockBatch>()
    val products = mutableMapOf<String, Product>()

    /** Observes changes to stored stock batches. */
    override fun observeBatches(): Flow<List<StockBatch>> = flowOf(batches.values.toList())

    val entriesStream = MutableStateFlow<List<StockEntry>>(emptyList())

    /** Observes stock entries together with their product information. */
    override fun observeEntries(): Flow<List<StockEntry>> = entriesStream

    /** Reads the current stock batches. */
    override suspend fun getBatches(): List<StockBatch> = batches.values.toList()

    /** Reads the current stock entries with product information. */
    override suspend fun getEntries(): List<StockEntry> =
        batches.values.mapNotNull { b ->
            products[b.productId]?.let { StockEntry(it, b) }
        }

    /** Reads a stock batch by identifier, or null when absent. */
    override suspend fun getBatch(id: String): StockBatch? = batches[id]

    /** Adds a stock batch. */
    override suspend fun addBatch(batch: StockBatch): DomainResult<Unit> {
        batches[batch.id] = batch
        return DomainResult.Success(Unit)
    }

    /** Persists changes to a stock batch. */
    override suspend fun updateBatch(batch: StockBatch): DomainResult<Unit> {
        batches[batch.id] = batch
        return DomainResult.Success(Unit)
    }

    /** Deletes a stock batch by identifier. */
    override suspend fun deleteBatch(id: String): DomainResult<Unit> {
        batches.remove(id)
        return DomainResult.Success(Unit)
    }

    /** Applies stock deductions as one atomic operation. */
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

/** Test double for recipe repository operations. */
internal class FakeRecipeRepository : RecipeRepository {
    val recipes = mutableMapOf<String, Recipe>()
    val cache = mutableMapOf<String, Recipe>()
    var searchResult: DomainResult<List<CatalogRecipeSummary>>? = null
    var candidatesResult: DomainResult<List<Recipe>>? = null

    /** Searches the recipe catalog using the supplied query. */
    override suspend fun searchRecipes(query: String): DomainResult<List<CatalogRecipeSummary>> =
        searchResult
            ?: DomainResult.Success(
                recipes.values
                    .filter { it.title.contains(query, ignoreCase = true) }
                    .map { CatalogRecipeSummary(it.id, it.title, it.imageUrl) },
            )

    /** Loads recipe details for the specified identifier. */
    override suspend fun getDetails(recipeId: String): DomainResult<Recipe?> = DomainResult.Success(recipes[recipeId] ?: cache[recipeId])

    /** Loads recipe candidates for recommendation calculations. */
    override suspend fun getRecommendationCandidates(): DomainResult<List<Recipe>> =
        candidatesResult
            ?: DomainResult.Success(recipes.values.toList())

    /** Caches recipe data for later use. */
    override suspend fun cacheViewed(recipe: Recipe): DomainResult<Unit> {
        cache[recipe.id] = recipe
        return DomainResult.Success(Unit)
    }

    /** Deletes a personal recipe by identifier. */
    override suspend fun deletePersonal(recipeId: String): DomainResult<Unit> {
        if (recipes.remove(recipeId) == null && cache.remove(recipeId) == null) {
            return DomainResult.Failure(DomainError.NotFound("Recipe", recipeId))
        }
        return DomainResult.Success(Unit)
    }
}

/** Test double for meal plan repository operations. */
internal class FakeMealPlanRepository : MealPlanRepository {
    val selections = mutableListOf<MealPlanSelection>()

    /** Observes changes to the meal plan selections. */
    override fun observeSelections(): Flow<List<MealPlanSelection>> = flowOf(selections.toList())

    /** Reads the current meal plan selections. */
    override suspend fun getSelections(): List<MealPlanSelection> = selections.toList()

    /** Persists a recipe selection in the meal plan. */
    override suspend fun saveSelection(selection: MealPlanSelection): DomainResult<Unit> {
        selections.removeAll { it.recipeId == selection.recipeId }
        selections += selection
        return DomainResult.Success(Unit)
    }

    /** Updates the portion count for the selected recipe. */
    override suspend fun setPortions(
        recipeId: String,
        portions: Int,
    ): DomainResult<Unit> {
        val index = selections.indexOfFirst { it.recipeId == recipeId }
        if (index == -1) return DomainResult.Failure(DomainError.NotFound("MealPlanSelection", recipeId))
        selections[index] = selections[index].copy(portions = portions)
        return DomainResult.Success(Unit)
    }

    /** Removes a recipe selection from the meal plan. */
    override suspend fun removeSelection(recipeId: String): DomainResult<Unit> {
        selections.removeAll { it.recipeId == recipeId }
        return DomainResult.Success(Unit)
    }
}

/** Test double for shopping repository operations. */
internal class FakeShoppingRepository : ShoppingRepository {
    val items = mutableListOf<ShoppingItem>()

    /** Observes changes to the shopping list. */
    override fun observeItems(): Flow<List<ShoppingItem>> = flowOf(items.toList())

    /** Reads the current shopping items. */
    override suspend fun getItems(): List<ShoppingItem> = items.toList()

    /** Replaces generated shopping items without removing manual entries. */
    override suspend fun replaceGeneratedItems(items: List<ShoppingItem>): DomainResult<Unit> {
        require(items.all { it.source == ShoppingSource.GENERATED })
        this.items.removeAll { it.source == ShoppingSource.GENERATED }
        this.items.addAll(items)
        return DomainResult.Success(Unit)
    }

    /** Persists a manually entered shopping item. */
    override suspend fun saveManualItem(item: ShoppingItem): DomainResult<Unit> {
        require(item.source == ShoppingSource.MANUAL)
        items.removeAll { it.id == item.id && it.source == ShoppingSource.MANUAL }
        items.add(item)
        return DomainResult.Success(Unit)
    }

    /** Removes a manually entered shopping item. */
    override suspend fun deleteManualItem(id: String): DomainResult<Unit> {
        items.removeAll { it.id == id && it.source == ShoppingSource.MANUAL }
        return DomainResult.Success(Unit)
    }

    /** Updates the checked state of a manual shopping item. */
    override suspend fun setManualChecked(
        id: String,
        checked: Boolean,
    ): DomainResult<Unit> {
        items.replaceAll { if (it.id == id && it.source == ShoppingSource.MANUAL) it.copy(checked = checked) else it }
        return DomainResult.Success(Unit)
    }

    /** Updates the checked state of a generated shopping item. */
    override suspend fun setGeneratedChecked(
        id: String,
        checked: Boolean,
    ): DomainResult<Unit> {
        items.replaceAll { if (it.id == id && it.source == ShoppingSource.GENERATED) it.copy(checked = checked) else it }
        return DomainResult.Success(Unit)
    }
}
