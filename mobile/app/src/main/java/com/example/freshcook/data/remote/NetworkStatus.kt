package com.example.freshcook.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Проверка сети — подсказка; реальные сбои всё равно обрабатывает сетевой слой. */
fun interface NetworkStatus {
    fun hasNetwork(): Boolean
}

class AndroidNetworkStatus
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : NetworkStatus {
        private val connectivity = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        override fun hasNetwork(): Boolean {
            val active = connectivity.activeNetwork ?: return false
            val capabilities = connectivity.getNetworkCapabilities(active) ?: return false
            return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
    }
