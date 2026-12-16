package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.scanner.AmbientLightSensor
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Maps ambient light readings to a low-light state, preserving an unavailable sensor as null. */
class ObserveLowLightUseCase(
    private val sensor: AmbientLightSensor,
) {
    /** Maps ambient light readings to a low-light state, preserving an unavailable sensor as null. */
    operator fun invoke() = sensor.observeLux().map { lux -> lux?.let { it < 35f } }.distinctUntilChanged()
}
