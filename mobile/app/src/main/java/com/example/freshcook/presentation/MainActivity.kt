package com.example.freshcook.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.freshcook.di.AppInfo
import com.example.freshcook.presentation.ui.gallery.FreshCookComponentGalleryDemo
import com.example.freshcook.presentation.ui.theme.FreshCookTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var appInfo: AppInfo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FreshCookTheme {
                // HomeScreen(title = appInfo.title)
                FreshCookComponentGalleryDemo()
            }
        }
    }
}
