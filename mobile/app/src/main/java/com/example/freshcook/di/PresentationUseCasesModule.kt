package com.example.freshcook.di

import com.example.freshcook.domain.repository.SettingsRepository
import com.example.freshcook.domain.repository.StockRepository
import com.example.freshcook.domain.usecase.ObserveStockEntriesUseCase
import com.example.freshcook.domain.usecase.ObserveUserSettingsUseCase
import com.example.freshcook.domain.usecase.SetThemeModeUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object PresentationUseCasesModule {
    @Provides
    fun provideObserveStockEntries(repository: StockRepository) = ObserveStockEntriesUseCase(repository)

    @Provides
    fun provideObserveSettings(repository: SettingsRepository) = ObserveUserSettingsUseCase(repository)

    @Provides
    fun provideSetThemeMode(repository: SettingsRepository) = SetThemeModeUseCase(repository)
}
