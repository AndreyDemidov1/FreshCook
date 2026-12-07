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

@Module
@InstallIn(SingletonComponent::class)
object HardwareModule {
    @Provides fun provideExpiryReminderGateway(
        @ApplicationContext context: Context,
    ): ExpiryReminderGateway = AndroidExpiryReminderGateway(context)

    @Provides fun provideManageExpiryReminders(gateway: ExpiryReminderGateway) = ManageExpiryRemindersUseCase(gateway)

    @Provides fun providePhotoStore(
        @ApplicationContext context: Context,
    ): PhotoStore = LocalPhotoStore(context)

    @Provides fun provideImportPhoto(store: PhotoStore) = ImportPhotoUseCase(store)

    @Provides fun provideLightSensor(
        @ApplicationContext context: Context,
    ): AmbientLightSensor = AndroidAmbientLightSensor(context)

    @Provides fun provideObserveLowLight(sensor: AmbientLightSensor) = ObserveLowLightUseCase(sensor)

    @Provides fun provideCameraSessionFactory(
        @ApplicationContext context: Context,
    ): CameraScanSessionFactory = CameraScanSessionFactory { onError -> MlKitCameraScanSession(context, onError) }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface HardwareDependencies {
    fun manageExpiryReminders(): ManageExpiryRemindersUseCase

    fun importPhoto(): ImportPhotoUseCase

    fun observeLowLight(): ObserveLowLightUseCase

    fun cameraSessionFactory(): CameraScanSessionFactory
}
