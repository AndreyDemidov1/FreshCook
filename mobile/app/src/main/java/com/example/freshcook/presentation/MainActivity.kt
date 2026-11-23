package com.example.freshcook.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.freshcook.presentation.ui.gallery.FreshCookComponentGalleryDemo
import com.example.freshcook.presentation.ui.theme.FreshCookTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FreshCookTheme {
                FreshCookComponentGalleryDemo()
            }
        }
    }
}
