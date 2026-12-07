package com.example.freshcook.presentation.scanner

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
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
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.lifecycle.repeatOnLifecycle
import com.example.freshcook.di.HardwareDependencies
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.usecase.ScanProductCodeUseCase
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.launch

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

@Composable
private fun CameraBarcodePreview(onCode: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val latestCode by rememberUpdatedState(onCode)
    val previewView = remember(context) { PreviewView(context).apply { implementationMode = PreviewView.ImplementationMode.COMPATIBLE } }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var torch by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val dependencies =
        remember(context) {
            EntryPointAccessors.fromApplication(context.applicationContext, HardwareDependencies::class.java)
        }
    val factory = remember(dependencies) { dependencies.cameraSessionFactory() }
    val lowLight = rememberLowLight(dependencies)
    DisposableEffect(previewView, lifecycle) {
        val executor = ContextCompat.getMainExecutor(context)
        val future = ProcessCameraProvider.getInstance(context)
        val session = factory.create { error = it }
        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
        val analysis = session.analysis
        var provider: ProcessCameraProvider? = null
        var active = true
        val scanJob =
            scope.launch {
                val result = ScanProductCodeUseCase(session)()
                if (active && result is DomainResult.Success) latestCode(result.value)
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
            scanJob.cancel()
            camera?.cameraControl?.enableTorch(false)
            provider?.unbind(preview, analysis)
            session.close()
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

/** Sensor collection follows the visible scanner lifecycle. */
@Composable
private fun rememberLowLight(dependencies: HardwareDependencies): Boolean? {
    val lifecycle = LocalLifecycleOwner.current
    val observe = remember(dependencies) { dependencies.observeLowLight() }
    var lowLight by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(lifecycle, observe) {
        lifecycle.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            observe().collect { lowLight = it }
        }
    }
    return lowLight
}
