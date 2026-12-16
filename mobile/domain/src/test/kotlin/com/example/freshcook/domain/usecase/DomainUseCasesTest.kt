package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.BatchDeduction
import com.example.freshcook.domain.model.MealPlanSelection
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.Recipe
import com.example.freshcook.domain.model.RecipeIngredient
import com.example.freshcook.domain.model.ShoppingItem
import com.example.freshcook.domain.model.ShoppingSource
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.scanner.CodeScanner
import com.example.freshcook.domain.scanner.ScanResult
import com.example.freshcook.domain.testutil.FakeMealPlanRepository
import com.example.freshcook.domain.testutil.FakeProductRepository
import com.example.freshcook.domain.testutil.FakeRecipeRepository
import com.example.freshcook.domain.testutil.FakeShoppingRepository
import com.example.freshcook.domain.testutil.FakeStockRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Regression tests for domain use cases. */
class DomainUseCasesTest {
    private val today = LocalDate.of(2026, 12, 13)
    private val clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneOffset.UTC)

    private fun num(n: String) = BigDecimal(n)

    private fun product(
        id: String,
        name: String,
        gtin: String? = null,
    ) = Product(id, name, "food", gtin)

    private fun ingredient(
        name: String,
        amount: String,
        unit: MeasurementUnit,
        id: String? = null,
    ) = RecipeIngredient(name, num(amount), unit, id)

    private fun recipe(
        id: String,
        servings: Int = 2,
        vararg ing: RecipeIngredient,
    ) = Recipe(id, id, servings, ing.toList(), listOf("Приготовить"))

    private fun batch(
        id: String,
        productId: String,
        amount: String,
        unit: MeasurementUnit,
        expiry: LocalDate? = today.plusDays(2),
        confirmed: Boolean = false,
    ) = StockBatch(id, productId, num(amount), unit, expiry, "fridge", confirmed)

    private fun <T> success(result: DomainResult<T>): T =
        when (result) {
            is DomainResult.Success -> result.value
            is DomainResult.Failure -> throw AssertionError("Expected success, got ${result.error}")
        }

    private fun error(result: DomainResult<*>): DomainError =
        when (result) {
            is DomainResult.Success -> throw AssertionError("Expected failure")
            is DomainResult.Failure -> result.error
        }

    private fun calculation(
        recipeRepo: FakeRecipeRepository,
        planRepo: FakeMealPlanRepository,
        stockRepo: FakeStockRepository,
    ) = CalculateMissingIngredientsUseCase(planRepo, GetRecipeDetailsUseCase(recipeRepo), stockRepo, clock)

    /** Test case: lookup product prefers cache and avoids network. */
    @Test fun lookupProductPrefersCacheAndAvoidsNetwork() =
        runBlocking {
            val repo = FakeProductRepository()
            val milk = product("milk", "Молоко", "4601234567893")
            repo.products[milk.id] = milk
            assertEquals(milk, success(LookupProductUseCase(repo)("4601234567893")))
            assertEquals(0, repo.remoteCalls)
        }

    /** Test case: lookup product fetches and caches remote result. */
    @Test fun lookupProductFetchesAndCachesRemoteResult() =
        runBlocking {
            val repo = FakeProductRepository()
            val milk = product("milk", "Молоко", "4601234567893")
            repo.remote = DomainResult.Success(milk)
            assertEquals(milk, success(LookupProductUseCase(repo)("4601234567893")))
            assertEquals(milk, repo.products["milk"])
            assertEquals(1, repo.saveCalls)
        }

    /** Test case: lookup product offline does not invent product. */
    @Test fun lookupProductOfflineDoesNotInventProduct() =
        runBlocking {
            val repo = FakeProductRepository()
            repo.remote = DomainResult.Failure(DomainError.Offline)
            assertEquals(DomainError.Offline, error(LookupProductUseCase(repo)("4601234567893")))
        }

    /** Test case: add stock batch validates and saves. */
    @Test fun addStockBatchValidatesAndSaves() =
        runBlocking {
            val products = FakeProductRepository()
            products.products["milk"] = product("milk", "Молоко")
            val stock = FakeStockRepository()
            val useCase = AddStockBatchUseCase(stock, products)
            val valid = batch("b", "milk", "2", MeasurementUnit.LITER)
            success(useCase(valid))
            assertEquals(valid, stock.batches["b"])
            assertTrue(error(useCase(valid.copy(id = "bad", quantity = num("-1")))) is DomainError.InvalidInput)
        }

    /** Test case: update stock batch allows zero but not negative. */
    @Test fun updateStockBatchAllowsZeroButNotNegative() =
        runBlocking {
            val stock = FakeStockRepository()
            stock.batches["b"] = batch("b", "milk", "100", MeasurementUnit.GRAM)
            val useCase = UpdateStockBatchUseCase(stock)
            success(useCase(stock.batches.getValue("b").copy(quantity = BigDecimal.ZERO)))
            assertEquals(
                0,
                stock.batches
                    .getValue("b")
                    .quantity
                    .signum(),
            )
            assertTrue(error(useCase(stock.batches.getValue("b").copy(quantity = num("-1")))) is DomainError.InvalidInput)
        }

    /** Test case: get expiring products separates expired and expiring. */
    @Test fun getExpiringProductsSeparatesExpiredAndExpiring() =
        runBlocking {
            val stock = FakeStockRepository()
            stock.batches["expired"] = batch("expired", "milk", "1", MeasurementUnit.LITER, today.minusDays(1))
            stock.batches["soon"] = batch("soon", "milk", "1", MeasurementUnit.LITER, today.plusDays(2))
            stock.batches["later"] = batch("later", "milk", "1", MeasurementUnit.LITER, today.plusDays(8))
            stock.batches["unknown"] = batch("unknown", "milk", "1", MeasurementUnit.LITER, null)
            val result = success(GetExpiringProductsUseCase(stock, clock)(3))
            assertEquals(listOf("expired"), result.expired.map { it.id })
            assertEquals(listOf("soon"), result.expiring.map { it.id })
            assertEquals(3, result.calendar.size)
        }

    /** Test case: search recipes does not depend on stock. */
    @Test fun searchRecipesDoesNotDependOnStock() =
        runBlocking {
            val recipes = FakeRecipeRepository()
            recipes.recipes["pasta"] = recipe("pasta")
            assertEquals(1, success(SearchRecipesUseCase(recipes)("pas")).size)
            assertTrue(error(SearchRecipesUseCase(recipes)("   ")) is DomainError.InvalidInput)
        }

    /** Test case: get recipe details returns not found. */
    @Test fun getRecipeDetailsReturnsNotFound() =
        runBlocking {
            assertTrue(error(GetRecipeDetailsUseCase(FakeRecipeRepository())("missing")) is DomainError.NotFound)
        }

    /** Test case: select recipe saves one selection and reuses it. */
    @Test fun selectRecipeSavesOneSelectionAndReusesIt() =
        runBlocking {
            val repo = FakeRecipeRepository().apply { recipes["pasta"] = recipe("pasta") }
            val plan = FakeMealPlanRepository()
            val useCase = SelectRecipeUseCase(plan, GetRecipeDetailsUseCase(repo))
            success(useCase("pasta", 2))
            success(useCase("pasta", 3))
            assertEquals(listOf(MealPlanSelection("pasta", 3)), plan.selections)
            assertTrue(error(useCase("pasta", 0)) is DomainError.InvalidInput)
        }

    /** Test case: saved portions are reloaded and purchases recalculated. */
    @Test fun savedPortionsAreReloadedAndPurchasesRecalculated() =
        runBlocking {
            val recipes =
                FakeRecipeRepository().apply {
                    this.recipes["salad"] = recipe("salad", 1, ingredient("Морковь", "1", MeasurementUnit.PIECE))
                }
            val plan = FakeMealPlanRepository()
            val details = GetRecipeDetailsUseCase(recipes)
            val select = SelectRecipeUseCase(plan, details)
            val getPortions = GetPlannedPortionsUseCase(plan)
            val shopping = FakeShoppingRepository()
            val manual = ShoppingItem("manual", "Соль", num("1"), MeasurementUnit.PIECE, ShoppingSource.MANUAL)
            success(shopping.saveManualItem(manual))
            val generate = GenerateShoppingListUseCase(calculation(recipes, plan, FakeStockRepository()), shopping)

            assertEquals(null, getPortions("salad"))
            success(select("salad", 2))
            assertEquals(2, getPortions("salad"))
            assertEquals(0, success(generate()).single().quantity.compareTo(num("2")))
            success(select("salad", 5))
            assertEquals(5, GetPlannedPortionsUseCase(plan)("salad"))
            assertEquals(listOf(MealPlanSelection("salad", 5)), plan.selections)
            assertEquals(0, success(generate()).single().quantity.compareTo(num("5")))
            assertTrue(manual in shopping.items)
            success(RemoveFromMealPlanUseCase(plan)("salad"))
            assertEquals(null, getPortions("salad"))
        }

    /** Test case: calculate missing aggregates recipes without double subtracting stock. */
    @Test fun calculateMissingAggregatesRecipesWithoutDoubleSubtractingStock() =
        runBlocking {
            val products = FakeStockRepository()
            products.products["milk"] = product("milk", "Молоко")
            products.products["eggs"] = product("eggs", "Яйца")
            products.batches["milk-batch"] = batch("milk-batch", "milk", "400", MeasurementUnit.MILLILITER)
            products.batches["egg-batch"] = batch("egg-batch", "eggs", "4", MeasurementUnit.PIECE)
            val recipes =
                FakeRecipeRepository().apply {
                    this.recipes["pancake"] =
                        recipe(
                            "pancake",
                            1,
                            ingredient("Молоко", "500", MeasurementUnit.MILLILITER),
                            ingredient("Яйца", "2", MeasurementUnit.PIECE),
                        )
                    this.recipes["omelet"] =
                        recipe(
                            "omelet",
                            1,
                            ingredient("Молоко", "100", MeasurementUnit.MILLILITER),
                            ingredient("Яйца", "3", MeasurementUnit.PIECE),
                        )
                }
            val plan =
                FakeMealPlanRepository().apply {
                    selections +=
                        listOf(MealPlanSelection("pancake", 1), MealPlanSelection("omelet", 1))
                }
            val missing = success(calculation(recipes, plan, products)()).missing.associateBy { it.name }
            assertEquals(0, missing.getValue("Молоко").quantity.compareTo(num("200")))
            assertEquals(MeasurementUnit.MILLILITER, missing.getValue("Молоко").unit)
            assertEquals(0, missing.getValue("Яйца").quantity.compareTo(num("1")))
            assertEquals(2, missing.size)
        }

    /** Test case: calculate missing converts kilograms to grams and liters to milliliters. */
    @Test fun calculateMissingConvertsKilogramsToGramsAndLitersToMilliliters() =
        runBlocking {
            val stock =
                FakeStockRepository().apply {
                    products["flour"] = product("flour", "Мука")
                    products["milk"] = product("milk", "Молоко")
                    batches["flour"] = batch("flour", "flour", "750", MeasurementUnit.GRAM)
                    batches["milk"] = batch("milk", "milk", "1", MeasurementUnit.LITER)
                }
            val repo =
                FakeRecipeRepository().apply {
                    recipes["r"] =
                        recipe(
                            "r",
                            1,
                            ingredient("Мука", "1", MeasurementUnit.KILOGRAM),
                            ingredient("Молоко", "1500", MeasurementUnit.MILLILITER),
                        )
                }
            val plan = FakeMealPlanRepository().apply { selections += MealPlanSelection("r", 1) }
            val result = success(calculation(repo, plan, stock)()).missing.associateBy { it.name }
            assertEquals(0, result.getValue("Мука").quantity.compareTo(num("250")))
            assertEquals(0, result.getValue("Молоко").quantity.compareTo(num("500")))
        }

    /** Test case: calculate missing scales portions and ignores expired and unconfirmed stock. */
    @Test fun calculateMissingScalesPortionsAndIgnoresExpiredAndUnconfirmedStock() =
        runBlocking {
            val stock =
                FakeStockRepository().apply {
                    products["milk"] = product("milk", "Молоко")
                    batches["expired"] = batch("expired", "milk", "900", MeasurementUnit.MILLILITER, today.minusDays(1))
                    batches["unknown"] = batch("unknown", "milk", "400", MeasurementUnit.MILLILITER, null)
                    batches["valid"] = batch("valid", "milk", "150", MeasurementUnit.MILLILITER)
                }
            val repo =
                FakeRecipeRepository().apply {
                    recipes["r"] =
                        recipe(
                            "r",
                            2,
                            ingredient("Молоко", "200", MeasurementUnit.MILLILITER),
                        )
                }
            val plan = FakeMealPlanRepository().apply { selections += MealPlanSelection("r", 4) }
            val result = success(calculation(repo, plan, stock)()).missing.single()
            assertEquals(0, result.quantity.compareTo(num("250")))
            stock.batches["unknown"] = stock.batches.getValue("unknown").copy(confirmedUsableWithoutExpiry = true)
            assertTrue(success(calculation(repo, plan, stock)()).missing.isEmpty())
        }

    /** Test case: calculate missing requests clarification instead of guessing conversions. */
    @Test fun calculateMissingRequestsClarificationInsteadOfGuessingConversions() =
        runBlocking {
            val repo =
                FakeRecipeRepository().apply {
                    recipes["r"] =
                        recipe(
                            "r",
                            1,
                            ingredient("Молоко", "1", MeasurementUnit.CUP),
                        )
                }
            val plan = FakeMealPlanRepository().apply { selections += MealPlanSelection("r", 1) }
            assertTrue(error(calculation(repo, plan, FakeStockRepository())()) is DomainError.ClarificationRequired)
            repo.recipes["r"] = recipe("r", 1, ingredient("Молоко", "100", MeasurementUnit.GRAM))
            val stock =
                FakeStockRepository().apply {
                    products["milk"] = product("milk", "Молоко")
                    batches["milk"] = batch("milk", "milk", "1", MeasurementUnit.LITER)
                }
            assertTrue(error(calculation(repo, plan, stock)()) is DomainError.ClarificationRequired)
        }

    /** Test case: calculate missing does not produce item when enough stock. */
    @Test fun calculateMissingDoesNotProduceItemWhenEnoughStock() =
        runBlocking {
            val stock =
                FakeStockRepository().apply {
                    products["eggs"] = product("eggs", "Яйца")
                    batches["eggs"] = batch("eggs", "eggs", "5", MeasurementUnit.PIECE)
                }
            val repo =
                FakeRecipeRepository().apply {
                    recipes["r"] =
                        recipe(
                            "r",
                            1,
                            ingredient("Яйца", "2", MeasurementUnit.PIECE),
                        )
                }
            val plan = FakeMealPlanRepository().apply { selections += MealPlanSelection("r", 1) }
            assertTrue(success(calculation(repo, plan, stock)()).missing.isEmpty())
        }

    /** Test case: recommend recipes separates available and missing and prioritizes expiry. */
    @Test fun recommendRecipesSeparatesAvailableAndMissingAndPrioritizesExpiry() =
        runBlocking {
            val stock =
                FakeStockRepository().apply {
                    products["eggs"] = product("eggs", "Яйца")
                    products["milk"] = product("milk", "Молоко")
                    batches["eggs"] = batch("eggs", "eggs", "5", MeasurementUnit.PIECE, today.plusDays(1))
                    batches["milk"] = batch("milk", "milk", "500", MeasurementUnit.MILLILITER, today.plusDays(3))
                }
            val repo =
                FakeRecipeRepository().apply {
                    recipes["omelet"] = recipe("omelet", 1, ingredient("Яйца", "2", MeasurementUnit.PIECE))
                    recipes["porridge"] = recipe("porridge", 1, ingredient("Молоко", "200", MeasurementUnit.MILLILITER))
                    recipes["pasta"] = recipe("pasta", 1, ingredient("Макароны", "300", MeasurementUnit.GRAM))
                }
            val result = success(RecommendRecipesUseCase(repo, stock, clock)())
            assertEquals(listOf("omelet", "porridge"), result.canCook.map { it.recipe.id })
            assertEquals(listOf("pasta"), result.needToBuy.map { it.recipe.id })
        }

    /** Test case: generate shopping list updates only generated items. */
    @Test fun generateShoppingListUpdatesOnlyGeneratedItems() =
        runBlocking {
            val repo =
                FakeRecipeRepository().apply {
                    recipes["r"] =
                        recipe(
                            "r",
                            1,
                            ingredient("Молоко", "200", MeasurementUnit.MILLILITER),
                        )
                }
            val plan = FakeMealPlanRepository().apply { selections += MealPlanSelection("r", 1) }
            val shopping =
                FakeShoppingRepository().apply {
                    items +=
                        ShoppingItem("manual", "Хлеб", num("1"), MeasurementUnit.PIECE, ShoppingSource.MANUAL, checked = true)
                }
            val useCase = GenerateShoppingListUseCase(calculation(repo, plan, FakeStockRepository()), shopping)
            val generated = success(useCase())
            assertEquals(1, generated.size)
            assertEquals(2, shopping.items.size)
            assertTrue(shopping.items.first { it.id == "manual" }.checked)
            success(useCase())
            assertEquals(2, shopping.items.size)
            plan.selections.clear()
            success(useCase())
            assertEquals(listOf("manual"), shopping.items.map { it.id })
        }

    /** Test case: update recipe portions recalculates shopping but does not spend stock. */
    @Test fun updateRecipePortionsRecalculatesShoppingButDoesNotSpendStock() =
        runBlocking {
            val repo =
                FakeRecipeRepository().apply {
                    recipes["r"] =
                        recipe(
                            "r",
                            2,
                            ingredient("Молоко", "200", MeasurementUnit.MILLILITER),
                        )
                }
            val stock =
                FakeStockRepository().apply {
                    products["milk"] = product("milk", "Молоко")
                    batches["milk"] = batch("milk", "milk", "50", MeasurementUnit.MILLILITER)
                }
            val plan = FakeMealPlanRepository().apply { selections += MealPlanSelection("r", 2) }
            val shopping = FakeShoppingRepository()
            val useCase =
                UpdateRecipePortionsUseCase(
                    plan,
                    GenerateShoppingListUseCase(calculation(repo, plan, stock), shopping),
                )
            success(useCase("r", 4))
            assertEquals(4, plan.selections.single().portions)
            assertEquals(
                0,
                shopping.items
                    .single()
                    .quantity
                    .compareTo(num("350")),
            )
            assertEquals(
                0,
                stock.batches
                    .getValue("milk")
                    .quantity
                    .compareTo(num("50")),
            )
        }

    /** Test case: manage manual shopping adds checks and removes but protects generated. */
    @Test fun manageManualShoppingAddsChecksAndRemovesButProtectsGenerated() =
        runBlocking {
            val shopping =
                FakeShoppingRepository().apply {
                    items +=
                        ShoppingItem("generated:milk", "Молоко", num("1"), MeasurementUnit.LITER, ShoppingSource.GENERATED)
                }
            val useCase = ManageManualShoppingItemUseCase(shopping)
            success(useCase(ManualShoppingAction.Save("bread", "Хлеб", num("2"), MeasurementUnit.PIECE)))
            success(useCase(ManualShoppingAction.SetChecked("bread", true)))
            assertTrue(shopping.items.first { it.id == "bread" }.checked)
            assertTrue(error(useCase(ManualShoppingAction.Remove("generated:milk"))) is DomainError.Conflict)
            success(useCase(ManualShoppingAction.Remove("bread")))
            assertEquals(listOf("generated:milk"), shopping.items.map { it.id })
        }

    /** Test case: confirm cooking requires explicit confirmation and atomic check. */
    @Test fun confirmCookingRequiresExplicitConfirmationAndAtomicCheck() =
        runBlocking {
            val stock =
                FakeStockRepository().apply {
                    batches["milk"] = batch("milk", "milk", "300", MeasurementUnit.MILLILITER)
                    batches["eggs"] = batch("eggs", "eggs", "3", MeasurementUnit.PIECE)
                }
            val useCase = ConfirmCookingUseCase(stock)
            assertTrue(error(useCase(listOf(BatchDeduction("milk", num("100"))), false)) is DomainError.InvalidInput)
            assertTrue(
                error(
                    useCase(
                        listOf(
                            BatchDeduction("milk", num("100")),
                            BatchDeduction("eggs", num("4")),
                        ),
                        true,
                    ),
                ) is DomainError.InvalidInput,
            )
            assertEquals(
                0,
                stock.batches
                    .getValue("milk")
                    .quantity
                    .compareTo(num("300")),
            )
            success(useCase(listOf(BatchDeduction("milk", num("100"))), true))
            assertEquals(
                0,
                stock.batches
                    .getValue("milk")
                    .quantity
                    .compareTo(num("200")),
            )
        }

    /** Test case: cache viewed recipe preserves ingredients for offline open. */
    @Test fun cacheViewedRecipePreservesIngredientsForOfflineOpen() =
        runBlocking {
            val repo = FakeRecipeRepository()
            val original = recipe("r", 2, ingredient("Мука", "100", MeasurementUnit.GRAM))
            success(CacheViewedRecipeUseCase(repo)(original))
            assertEquals(original, success(GetRecipeDetailsUseCase(repo)("r")))
        }

    /** Test case: scan product code handles result without android. */
    @Test fun scanProductCodeHandlesResultWithoutAndroid() =
        runBlocking {
            val scanned = ScanProductCodeUseCase(CodeScanner { ScanResult.Detected("4601234567893") })
            assertEquals("4601234567893", success(scanned()))
            val denied = ScanProductCodeUseCase(CodeScanner { ScanResult.PermissionDenied })
            assertEquals(DomainError.CameraPermissionDenied, error(denied()))
        }
}
