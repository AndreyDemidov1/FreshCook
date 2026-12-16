package com.example.freshcook.di

import android.content.Context
import com.example.freshcook.BuildConfig
import com.example.freshcook.data.remote.AndroidNetworkStatus
import com.example.freshcook.data.remote.CatalogApi
import com.example.freshcook.data.remote.NetworkStatus
import com.example.freshcook.data.remote.RemoteCallExecutor
import com.example.freshcook.data.remote.auth.AccessTokenProvider
import com.example.freshcook.data.remote.auth.InMemoryAccessTokenProvider
import com.example.freshcook.data.remote.auth.SupabaseAuthApi
import com.example.freshcook.data.remote.auth.SupabaseAuthInterceptor
import com.example.freshcook.data.remote.error.NetworkErrorHandler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/** Hilt providers for serialization, networking and remote API clients. */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    /** Provides json for dependency injection. */
    @Provides @Singleton
    fun provideJson(): Json =
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }

    /** Provides token provider for dependency injection. */
    @Provides @Singleton
    fun provideTokenProvider(store: InMemoryAccessTokenProvider): AccessTokenProvider = store

    /** Provides network status for dependency injection. */
    @Provides @Singleton
    fun provideNetworkStatus(
        @ApplicationContext context: Context,
    ): NetworkStatus = AndroidNetworkStatus(context)

    /** Provides error handler for dependency injection. */
    @Provides @Singleton
    fun provideErrorHandler(json: Json): NetworkErrorHandler = NetworkErrorHandler(json)

    /** Provides executor for dependency injection. */
    @Provides @Singleton
    fun provideExecutor(
        network: NetworkStatus,
        errors: NetworkErrorHandler,
    ): RemoteCallExecutor = RemoteCallExecutor(network, errors)

    /** Provides http client for dependency injection. */
    @Provides @Singleton
    fun provideHttpClient(tokenProvider: AccessTokenProvider): OkHttpClient {
        val logger =
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
                redactHeader("Authorization")
                redactHeader("apikey")
            }
        return OkHttpClient
            .Builder()
            .addInterceptor(SupabaseAuthInterceptor(BuildConfig.FRESHCOOK_SUPABASE_PUBLISHABLE_KEY, tokenProvider))
            .addInterceptor(logger)
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .callTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    /** Provides retrofit for dependency injection. */
    @Provides @Singleton
    fun provideRetrofit(
        client: OkHttpClient,
        json: Json,
    ): Retrofit {
        val url = BuildConfig.FRESHCOOK_SUPABASE_URL
        require(url.startsWith("https://") || (BuildConfig.DEBUG && url.startsWith("http://"))) {
            "Set freshcook.supabase.url in mobile/local.properties before connecting to API"
        }
        require(BuildConfig.FRESHCOOK_SUPABASE_PUBLISHABLE_KEY.isNotBlank()) {
            "Set freshcook.supabase.publishableKey in mobile/local.properties"
        }
        return Retrofit
            .Builder()
            .baseUrl(url.trimEnd('/') + "/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    /** Provides auth API for dependency injection. */
    @Provides @Singleton
    fun provideAuthApi(retrofit: Retrofit): SupabaseAuthApi = retrofit.create(SupabaseAuthApi::class.java)

    /** Provides api for dependency injection. */
    @Provides @Singleton
    fun provideApi(retrofit: Retrofit): CatalogApi = retrofit.create(CatalogApi::class.java)
}
