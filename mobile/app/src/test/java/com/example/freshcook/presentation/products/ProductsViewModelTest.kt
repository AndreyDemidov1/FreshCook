package com.example.freshcook.presentation.products

import androidx.lifecycle.ViewModelStore
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.BatchDeduction
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.Product
import com.example.freshcook.domain.model.StockBatch
import com.example.freshcook.domain.model.StockEntry
import com.example.freshcook.domain.repository.StockRepository
import com.example.freshcook.domain.usecase.ObserveStockEntriesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class ProductsViewModelTest {
    @get:Rule val mainDispatcherRule: TestWatcher = MainDispatcherRule()

    @Test fun loadingEmptyAndContentAreEmitted() =
        runTest {
            val viewModelStore = ViewModelStore()
            try {
                val entries = MutableStateFlow<List<StockEntry>>(emptyList())
                val viewModel = ProductsViewModel(ObserveStockEntriesUseCase(TestStockRepository(entries)))
                viewModelStore.put("subject", viewModel)
                assertEquals(ProductsUiState.Loading, viewModel.uiState.value)
                backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
                runCurrent()
                assertEquals(ProductsUiState.Empty, viewModel.uiState.value)
                entries.value =
                    listOf(
                        StockEntry(
                            Product("milk", "Молоко"),
                            StockBatch("b1", "milk", BigDecimal.ONE, MeasurementUnit.LITER, null, "fridge"),
                        ),
                    )
                runCurrent()
                assertTrue(viewModel.uiState.value is ProductsUiState.Content)
            } finally {
                viewModelStore.clear()
            }
        }

    @Test fun repositoryErrorIsShownAndRetryWorks() =
        runTest {
            val viewModelStore = ViewModelStore()
            try {
                var fail = true
                val entries = MutableStateFlow<List<StockEntry>>(emptyList())
                val observed =
                    flow {
                        if (fail) error("Room read failed")
                        emit(entries.value)
                    }
                val viewModel = ProductsViewModel(ObserveStockEntriesUseCase(TestStockRepository(observed)))
                viewModelStore.put("subject", viewModel)
                backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
                runCurrent()
                assertTrue(viewModel.uiState.value is ProductsUiState.Error)
                fail = false
                viewModel.retry()
                runCurrent()
                assertEquals(ProductsUiState.Empty, viewModel.uiState.value)
            } finally {
                viewModelStore.clear()
            }
        }
}

/** Main подменяется до запуска runTest и восстанавливается после его завершения. */
@OptIn(ExperimentalCoroutinesApi::class)
private class MainDispatcherRule(
    private val dispatcher: TestDispatcher = StandardTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

private class TestStockRepository(
    private val entries: Flow<List<StockEntry>>,
) : StockRepository {
    override fun observeEntries(): Flow<List<StockEntry>> = entries

    override fun observeBatches(): Flow<List<StockBatch>> = entries.map { list -> list.map { it.batch } }

    override suspend fun getEntries(): List<StockEntry> = emptyList()

    override suspend fun getBatches(): List<StockBatch> = emptyList()

    override suspend fun getBatch(id: String): StockBatch? = null

    override suspend fun addBatch(batch: StockBatch): DomainResult<Unit> = unsupported()

    override suspend fun updateBatch(batch: StockBatch): DomainResult<Unit> = unsupported()

    override suspend fun deleteBatch(id: String): DomainResult<Unit> = unsupported()

    override suspend fun deductAtomically(deductions: List<BatchDeduction>): DomainResult<Unit> = unsupported()

    private fun unsupported() = DomainResult.Failure(DomainError.StorageFailure("Операция недоступна в тесте чтения"))
}
