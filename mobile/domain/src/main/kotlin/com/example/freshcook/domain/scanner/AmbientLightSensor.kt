package com.example.freshcook.domain.scanner

import kotlinx.coroutines.flow.Flow

/** Domain contract exposing ambient light measurements without Android dependencies. */
fun interface AmbientLightSensor {
    /** Null indicates the device does not provide ambient light measurements. */
    fun observeLux(): Flow<Float?>
}
