package com.example.freshcook.di

import android.content.Context
import com.example.freshcook.domain.repository.ExpiryReminderGateway
import com.example.freshcook.domain.repository.PhotoStore
import com.example.freshcook.domain.scanner.AmbientLightSensor
import com.example.freshcook.domain.usecase.ImportPhotoUseCase
import com.example.freshcook.domain.usecase.ManageExpiryRemindersUseCase
import com.example.freshcook.domain.usecase.ObserveLowLightUseCase
import com.example.freshcook.platform.media.LocalPhotoStore
import com.example.freshcook.platform.notifications.AndroidExpiryReminderGateway
import com.example.freshcook.platform.scanner.AndroidAmbientLightSensor
import com.example.freshcook.platform.scanner.CameraScanSessionFactory
import com.example.freshcook.platform.scanner.MlKitCameraScanSession
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

/** Hilt providers connecting hardware and notification contracts to Android implementations. */
@Module
@InstallIn(SingletonComponent::class)
object HardwareModule {
    /** Provides expiry reminder gateway for dependency injection. */
    @Provides fun provideExpiryReminderGateway(
        @ApplicationContext context: Context,
    ): ExpiryReminderGateway = AndroidExpiryReminderGateway(context)

    /** Provides manage expiry reminders for dependency injection. */
    @Provides fun provideManageExpiryReminders(gateway: ExpiryReminderGateway) = ManageExpiryRemindersUseCase(gateway)

    /** Provides photo store for dependency injection. */
    @Provides fun providePhotoStore(
        @ApplicationContext context: Context,
    ): PhotoStore = LocalPhotoStore(context)

    /** Provides import photo for dependency injection. */
    @Provides fun provideImportPhoto(store: PhotoStore) = ImportPhotoUseCase(store)

    /** Provides light sensor for dependency injection. */
    @Provides fun provideLightSensor(
        @ApplicationContext context: Context,
    ): AmbientLightSensor = AndroidAmbientLightSensor(context)

    /** Provides observe low light for dependency injection. */
    @Provides fun provideObserveLowLight(sensor: AmbientLightSensor) = ObserveLowLightUseCase(sensor)

    /** Provides camera session factory for dependency injection. */
    @Provides fun provideCameraSessionFactory(
        @ApplicationContext context: Context,
    ): CameraScanSessionFactory = CameraScanSessionFactory { onError -> MlKitCameraScanSession(context, onError) }
}

/** Hilt entry point used to obtain hardware-related dependencies from Compose. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface HardwareDependencies {
    /** Exposes manage expiry reminders to the Android entry point. */
    fun manageExpiryReminders(): ManageExpiryRemindersUseCase

    /** Imports the source image into application-owned storage and returns its reference. */
    fun importPhoto(): ImportPhotoUseCase

    /** Exposes observe low light to the Android entry point. */
    fun observeLowLight(): ObserveLowLightUseCase

    /** Exposes camera session factory to the Android entry point. */
    fun cameraSessionFactory(): CameraScanSessionFactory
}
