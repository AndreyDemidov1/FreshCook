package com.example.freshcook.platform.scanner

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.freshcook.domain.scanner.AmbientLightSensor
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

/** Android implementation that exposes ambient light sensor readings as a flow. */
class AndroidAmbientLightSensor(
    private val context: Context,
) : AmbientLightSensor {
    /** Observes ambient light readings, with null for an unavailable sensor. */
    override fun observeLux() =
        callbackFlow<Float?> {
            val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val sensor = manager?.getDefaultSensor(Sensor.TYPE_LIGHT)
            val listener =
                object : SensorEventListener {
                    /** Processes new ambient light sensor readings. */
                    override fun onSensorChanged(event: SensorEvent) {
                        trySend(event.values.firstOrNull())
                    }

                    /** Receives sensor accuracy updates from Android. */
                    override fun onAccuracyChanged(
                        sensor: Sensor?,
                        accuracy: Int,
                    ) = Unit
                }
            if (manager == null || sensor == null || !manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)) {
                trySend(null)
                close()
            }
            awaitClose { manager?.unregisterListener(listener) }
        }
}
