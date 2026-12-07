package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.scanner.AmbientLightSensor
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class ObserveLowLightUseCase(
    private val sensor: AmbientLightSensor,
) {
    operator fun invoke() = sensor.observeLux().map { lux -> lux?.let { it < 35f } }.distinctUntilChanged()
}
