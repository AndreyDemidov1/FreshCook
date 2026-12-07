package com.example.freshcook.domain.scanner

import kotlinx.coroutines.flow.Flow

fun interface AmbientLightSensor {
    /** Null indicates the device does not provide ambient light measurements. */
    fun observeLux(): Flow<Float?>
}
