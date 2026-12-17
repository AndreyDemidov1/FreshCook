package com.example.freshcook

import android.app.Application
import com.example.freshcook.platform.notifications.ExpiryReminders
import dagger.hilt.android.HiltAndroidApp

/** Android application entry point used to initialize application-wide services. */
@HiltAndroidApp
class FreshCookApplication : Application() {
    /** Initializes application-wide services when Android creates the application. */
    override fun onCreate() {
        super.onCreate()
        ExpiryReminders.schedule(this)
    }
}
