package com.example.freshcook

import android.app.Application
import com.example.freshcook.platform.notifications.ExpiryReminders
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class FreshCookApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ExpiryReminders.schedule(this)
    }
}
