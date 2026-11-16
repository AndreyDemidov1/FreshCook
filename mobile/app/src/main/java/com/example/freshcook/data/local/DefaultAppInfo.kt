package com.example.freshcook.data.local

import com.example.freshcook.di.AppInfo
import javax.inject.Inject

class DefaultAppInfo
    @Inject
    constructor() : AppInfo {
        override val title: String = "FreshCook"
    }
