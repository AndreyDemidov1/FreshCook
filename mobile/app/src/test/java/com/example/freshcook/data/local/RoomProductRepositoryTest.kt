package com.example.freshcook.data.local

import com.example.freshcook.data.local.db.ProductDao
import com.example.freshcook.data.local.mapper.toEntity
import com.example.freshcook.data.local.repository.RoomProductRepository
import com.example.freshcook.data.remote.RemoteCatalogDataSource
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.Product
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Tests product repository cache fallback without Room or external network access. */
class RoomProductRepositoryTest {
    /** A cached product remains available when the remote request fails offline. */
    @Test
    fun cachedProductIsReturnedOffline() =
        runTest {
            val dao = mockk<ProductDao>()
            val remote = mockk<RemoteCatalogDataSource>()
            val product = Product("milk", "Milk", gtin = "4601234567893")
            coEvery { remote.findProduct("4601234567893") } returns DomainResult.Failure(DomainError.Offline)
            coEvery { dao.getByGtin("4601234567893") } returns product.toEntity()
            val repository = RoomProductRepository(dao, remote)
            assertEquals(DomainResult.Success(product), repository.fetchRemoteByGtin("4601234567893"))
            coVerify(exactly = 1) { dao.getByGtin("4601234567893") }
        }

    /** An absent cache entry does not hide a network failure. */
    @Test
    fun missingCachePreservesOfflineFailure() =
        runTest {
            val dao = mockk<ProductDao>()
            val remote = mockk<RemoteCatalogDataSource>()
            val failure = DomainResult.Failure(DomainError.Offline)
            coEvery { remote.findProduct("4601234567893") } returns failure
            coEvery { dao.getByGtin("4601234567893") } returns null
            assertEquals(failure, RoomProductRepository(dao, remote).fetchRemoteByGtin("4601234567893"))
        }
}
