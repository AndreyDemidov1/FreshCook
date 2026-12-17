package com.example.freshcook.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Проверка сети — подсказка; реальные сбои всё равно обрабатывает сетевой слой. */
fun interface NetworkStatus {
    /** Reports whether a network connection is available. */
    fun hasNetwork(): Boolean
}

/** Checks network availability using Android connectivity services. */
class AndroidNetworkStatus
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : NetworkStatus {
        private val connectivity = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        /** Reports whether a network connection is available. */
        override fun hasNetwork(): Boolean {
            val active = connectivity.activeNetwork ?: return false
            val capabilities = connectivity.getNetworkCapabilities(active) ?: return false
            return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
    }
