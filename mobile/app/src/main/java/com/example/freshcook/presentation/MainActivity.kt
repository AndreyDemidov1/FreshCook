package com.example.freshcook.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.freshcook.presentation.navigation.FreshCookApp
import dagger.hilt.android.AndroidEntryPoint

/** Hosts the Compose application and its Android window configuration. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    /** Initializes the activity window and Compose content. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { FreshCookApp() }
    }
}
