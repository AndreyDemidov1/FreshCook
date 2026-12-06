package com.example.freshcook.presentation.scanner

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.freshcook.domain.common.expandedUpcE
import com.example.freshcook.domain.common.scannedProductGtin
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

@Composable
fun CameraScannerDialog(
    onDismiss: () -> Unit,
    onCode: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current

    fun hasPermission() = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    var granted by remember { mutableStateOf(hasPermission()) }
    var denied by rememberSaveable { mutableStateOf(false) }
    var requested by rememberSaveable { mutableStateOf(false) }
    val permission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
            granted = allowed
            denied = !allowed
        }
    LaunchedEffect(granted, requested) {
        if (!granted && !requested) {
            requested = true
            permission.launch(Manifest.permission.CAMERA)
        }
    }
    DisposableEffect(lifecycle, context) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    val allowed = hasPermission()
                    if (granted && !allowed) denied = true
                    granted = allowed
                }
            }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Сканирование", style = MaterialTheme.typography.titleLarge)
                if (granted) {
                    CameraBarcodePreview(onCode = onCode)
                } else {
                    if (denied) {
                        Text("Камера нужна для сканирования. Можно разрешить доступ или ввести штрихкод вручную.")
                        FreshCookButton(
                            "Разрешить камеру",
                            { permission.launch(Manifest.permission.CAMERA) },
                            Modifier.fillMaxWidth(),
                        )
                        FreshCookButton(
                            "Настройки разрешений",
                            {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")),
                                    )
                                }
                            },
                            Modifier.fillMaxWidth(),
                            style = FreshCookButtonStyle.SECONDARY,
                        )
                    } else {
                        Text("Ожидаем разрешение на камеру…")
                    }
                }
                FreshCookButton("Ввести вручную", onDismiss, Modifier.fillMaxWidth(), style = FreshCookButtonStyle.SECONDARY)
            }
        }
    }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraBarcodePreview(onCode: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val latestCode by rememberUpdatedState(onCode)
    val previewView = remember(context) { PreviewView(context).apply { implementationMode = PreviewView.ImplementationMode.COMPATIBLE } }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var torch by remember { mutableStateOf(false) }
    val lowLight = rememberLowLight()
    DisposableEffect(previewView, lifecycle) {
        val executor = ContextCompat.getMainExecutor(context)
        val future = ProcessCameraProvider.getInstance(context)
        val options =
            BarcodeScannerOptions
                .Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_EAN_13,
                    Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E,
                    Barcode.FORMAT_ITF,
                    Barcode.FORMAT_CODE_128,
                    Barcode.FORMAT_QR_CODE,
                    Barcode.FORMAT_DATA_MATRIX,
                ).build()
        val scanner = BarcodeScanning.getClient(options)
        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
        val analysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
        var provider: ProcessCameraProvider? = null
        var active = true
        var delivered = false
        analysis.setAnalyzer(executor) { frame ->
            val image = frame.image
            if (!active || delivered || image == null) {
                frame.close()
            } else {
                try {
                    scanner
                        .process(InputImage.fromMediaImage(image, frame.imageInfo.rotationDegrees))
                        .addOnSuccessListener(executor) { codes ->
                            if (active && !delivered && codes.isNotEmpty()) {
                                val gtin =
                                    codes.firstNotNullOfOrNull { code ->
                                        code.rawValue?.let { raw ->
                                            if (code.format == Barcode.FORMAT_UPC_E) expandedUpcE(raw) else scannedProductGtin(raw)
                                        }
                                    }
                                if (gtin != null) {
                                    delivered = true
                                    latestCode(gtin)
                                } else {
                                    error = "Код распознан, но не содержит поддерживаемого GTIN"
                                }
                            }
                        }.addOnFailureListener(executor) {
                            if (active) error = "Не удалось распознать код. Попробуй ещё раз."
                        }.addOnCompleteListener(executor) { frame.close() }
                } catch (_: Exception) {
                    frame.close()
                    if (active) error = "Не удалось обработать кадр"
                }
            }
        }
        future.addListener({
            if (active) {
                try {
                    val available = future.get()
                    provider = available
                    val selector =
                        when {
                            available.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                            available.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                            else -> null
                        }
                    if (selector == null) {
                        error = "На устройстве нет доступной камеры"
                    } else {
                        camera = available.bindToLifecycle(lifecycle, selector, preview, analysis)
                    }
                } catch (_: Exception) {
                    error = "Не удалось запустить камеру. Используй ручной ввод."
                }
            }
        }, executor)
        onDispose {
            active = false
            analysis.clearAnalyzer()
            camera?.cameraControl?.enableTorch(false)
            provider?.unbind(preview, analysis)
            scanner.close()
        }
    }
    Box(Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(12.dp))) {
        AndroidView(factory = { previewView }, modifier = Modifier.matchParentSize())
        Box(
            Modifier
                .align(
                    Alignment.Center,
                ).width(190.dp)
                .height(150.dp)
                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
        )
    }
    Text("Наведи камеру на QR-код или штрихкод продукта", style = MaterialTheme.typography.bodyMedium)
    if (lowLight == true) Text("Мало света — попробуй включить фонарик", style = MaterialTheme.typography.bodySmall)
    if (camera?.cameraInfo?.hasFlashUnit() == true) {
        FreshCookButton(
            if (torch) "Выключить фонарик" else "Включить фонарик",
            {
                val desired = !torch
                val future = camera?.cameraControl?.enableTorch(desired)
                future?.addListener({
                    try {
                        future.get()
                        torch = desired
                    } catch (_: Exception) {
                        error = "Фонарик недоступен"
                    }
                }, ContextCompat.getMainExecutor(context))
            },
            Modifier.fillMaxWidth(),
            style = FreshCookButtonStyle.SECONDARY,
        )
    }
    error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
}

/** Optional hardware: light sensor is registered only while the scanner is resumed. */
@Composable
private fun rememberLowLight(): Boolean? {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    var lowLight by remember { mutableStateOf<Boolean?>(null) }
    DisposableEffect(context, lifecycle) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_LIGHT)
        val listener =
            object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    lowLight = event.values.firstOrNull()?.let { it < 35f }
                }

                override fun onAccuracyChanged(
                    sensor: Sensor?,
                    accuracy: Int,
                ) = Unit
            }

        fun start() {
            if (sensor != null) manager?.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> start()
                    Lifecycle.Event.ON_PAUSE -> manager?.unregisterListener(listener)
                    else -> Unit
                }
            }
        lifecycle.lifecycle.addObserver(observer)
        if (lifecycle.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) start()
        onDispose {
            lifecycle.lifecycle.removeObserver(observer)
            manager?.unregisterListener(listener)
        }
    }
    return lowLight
}
