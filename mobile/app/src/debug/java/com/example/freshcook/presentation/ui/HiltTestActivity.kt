package com.example.freshcook.presentation.ui

import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint

/** Debug-only host for composables that obtain real Hilt ViewModels in tests. */
@AndroidEntryPoint
class HiltTestActivity : ComponentActivity()
