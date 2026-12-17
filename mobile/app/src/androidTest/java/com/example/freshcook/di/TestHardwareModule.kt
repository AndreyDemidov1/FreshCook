package com.example.freshcook.di

import androidx.camera.core.ImageAnalysis
import com.example.freshcook.domain.repository.ExpiryReminderGateway
import com.example.freshcook.domain.repository.PhotoStore
import com.example.freshcook.domain.scanner.AmbientLightSensor
import com.example.freshcook.domain.scanner.ScanResult
import com.example.freshcook.domain.usecase.ImportPhotoUseCase
import com.example.freshcook.domain.usecase.ManageExpiryRemindersUseCase
import com.example.freshcook.domain.usecase.ObserveLowLightUseCase
import com.example.freshcook.platform.scanner.CameraScanSession
import com.example.freshcook.platform.scanner.CameraScanSessionFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import kotlinx.coroutines.flow.flowOf

/** Replaces device services with deterministic fakes in the instrumented test graph. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [HardwareModule::class])
object TestHardwareModule {
    @Provides
    fun provideReminderGateway(): ExpiryReminderGateway =
        object : ExpiryReminderGateway {
            override fun isAllowed() = true

            override fun cancelVisible() = Unit

            override fun requestCheck() = "test-check"

            override suspend fun awaitCheck(id: String) = "Тестовая проверка завершена"
        }

    @Provides
    fun provideReminders(gateway: ExpiryReminderGateway) = ManageExpiryRemindersUseCase(gateway)

    @Provides
    fun providePhotoStore(): PhotoStore = PhotoStore { it }

    @Provides
    fun provideImportPhoto(store: PhotoStore) = ImportPhotoUseCase(store)

    @Provides
    fun provideLightSensor(): AmbientLightSensor = AmbientLightSensor { flowOf(100f) }

    @Provides
    fun provideObserveLowLight(sensor: AmbientLightSensor) = ObserveLowLightUseCase(sensor)

    @Provides
    fun provideCameraFactory(): CameraScanSessionFactory =
        CameraScanSessionFactory {
            object : CameraScanSession {
                override val analysis = ImageAnalysis.Builder().build()

                override suspend fun scan(): ScanResult = ScanResult.Detected("4006381333931")

                override fun close() = Unit
            }
        }
}
