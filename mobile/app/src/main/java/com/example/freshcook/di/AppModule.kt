package com.example.freshcook.di

import com.example.freshcook.data.local.DefaultAppInfo
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    @Binds
    abstract fun bindAppInfo(implementation: DefaultAppInfo): AppInfo
}
