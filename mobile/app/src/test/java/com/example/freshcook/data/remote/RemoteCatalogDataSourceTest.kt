package com.example.freshcook.data.remote

import com.example.freshcook.data.remote.auth.AccessTokenProvider
import com.example.freshcook.data.remote.auth.SupabaseAuthInterceptor
import com.example.freshcook.data.remote.error.NetworkErrorHandler
import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Все запросы отправляются локальному MockWebServer, а не в реальный интернет. */
class RemoteCatalogDataSourceTest {
    private lateinit var server: MockWebServer
    private val json = Json { ignoreUnknownKeys = true }
    private lateinit var source: RemoteCatalogDataSource

    /** Initializes the remote catalog data source test fixture. */
    @Before fun init() {
        server = MockWebServer()
        server.start()
        val client =
            OkHttpClient
                .Builder()
                .addInterceptor(SupabaseAuthInterceptor("sb_publishable_test", AccessTokenProvider { "test-jwt" }))
                .build()
        val retrofit =
            Retrofit
                .Builder()
                .baseUrl(server.url("/"))
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
        source =
            RemoteCatalogDataSource(
                retrofit.create(CatalogApi::class.java),
                RemoteCallExecutor(NetworkStatus { true }, NetworkErrorHandler(json)),
            )
    }

    /** Releases resources created for the test. */
    @After fun close() {
        server.close()
    }

    /** Test case: product response is mapped and auth headers sent. */
    @Test fun productResponseIsMappedAndAuthHeadersSent() =
        runBlocking {
            server.enqueue(
                MockResponse
                    .Builder()
                    .code(200)
                    .body(
                        """{
            "barcode":"3017620422003","name":"Молоко","brand":null,
            "categories":["en:dairy"],"imageUrl":"https://example.org/milk.png","source":"openfoodfacts"
        }""",
                    ).build(),
            )
            val result = source.findProduct("3017620422003")
            assertTrue(result is DomainResult.Success)
            val product = (result as DomainResult.Success).value
            assertEquals("Молоко", product.name)
            assertNull(product.categoryId)
            assertEquals("3017620422003", product.gtin)
            val request = server.takeRequest()
            assertEquals("/functions/v1/products-lookup?gtin=3017620422003", request.url.encodedPath + "?" + request.url.encodedQuery)
            assertEquals("sb_publishable_test", request.headers["apikey"])
            assertEquals("Bearer test-jwt", request.headers["Authorization"])
        }

    /** Test case: search response maps two recipes. */
    @Test fun searchResponseMapsTwoRecipes() =
        runBlocking {
            server.enqueue(
                MockResponse
                    .Builder()
                    .code(200)
                    .body(
                        """{
            "items":[{"id":"52772","name":"Chicken","source":"themealdb"},
                     {"id":"52773","name":"Rice","source":"themealdb"}]
        }""",
                    ).build(),
            )
            val result = source.searchRecipes("chicken")
            assertTrue(result is DomainResult.Success)
            val items = (result as DomainResult.Success).value
            assertEquals(listOf("Chicken", "Rice"), items.map { it.title })
        }

    /** Test case: detail keeps unresolved measure text. */
    @Test fun detailKeepsUnresolvedMeasureText() =
        runBlocking {
            server.enqueue(
                MockResponse
                    .Builder()
                    .code(200)
                    .body(
                        """{
            "id":"52772","name":"Chicken","instructions":"Bake", "source":"themealdb",
            "ingredients":[{"name":"Flour","measureText":"1 cup","quantity":null,"unit":null}]
        }""",
                    ).build(),
            )
            val result = source.recipeDetails("52772")
            val detail = (result as DomainResult.Success).value
            assertEquals("1 cup", detail.ingredients.first().originalMeasureText)
            assertNull(detail.ingredients.first().quantity)
        }

    /** Test case: maps401 to authentication required. */
    @Test fun maps401ToAuthenticationRequired() =
        runBlocking {
            server.enqueue(
                MockResponse
                    .Builder()
                    .code(401)
                    .body("""{"message":"Invalid JWT"}""")
                    .build(),
            )
            assertEquals(DomainResult.Failure(DomainError.AuthenticationRequired), source.searchRecipes("milk"))
        }

    /** Test case: maps500 to external failure. */
    @Test fun maps500ToExternalFailure() =
        runBlocking {
            server.enqueue(
                MockResponse
                    .Builder()
                    .code(500)
                    .body("""{"error":{"code":"INTERNAL_ERROR","message":"Down"}}""")
                    .build(),
            )
            val result = source.searchRecipes("milk")
            assertTrue((result as DomainResult.Failure).error is DomainError.ExternalFailure)
        }

    /** Test case: invalid json does not crash. */
    @Test fun invalidJsonDoesNotCrash() =
        runBlocking {
            server.enqueue(
                MockResponse
                    .Builder()
                    .code(200)
                    .body("{invalid-json")
                    .build(),
            )
            val result = source.searchRecipes("milk")
            assertTrue((result as DomainResult.Failure).error is DomainError.ExternalFailure)
        }

    /** Test case: offline short circuits before request. */
    @Test fun offlineShortCircuitsBeforeRequest() =
        runBlocking {
            val offlineSource =
                RemoteCatalogDataSource(
                    Retrofit
                        .Builder()
                        .baseUrl(server.url("/"))
                        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                        .build()
                        .create(CatalogApi::class.java),
                    RemoteCallExecutor(NetworkStatus { false }, NetworkErrorHandler(json)),
                )
            val result = offlineSource.searchRecipes("milk")
            assertEquals(DomainResult.Failure(DomainError.Offline), result)
            assertEquals(0, server.requestCount)
        }

    /** Test case: validation does not hit network. */
    @Test fun validationDoesNotHitNetwork() =
        runBlocking {
            assertTrue(source.findProduct("bad") is DomainResult.Failure)
            assertEquals(0, server.requestCount)
        }
}
