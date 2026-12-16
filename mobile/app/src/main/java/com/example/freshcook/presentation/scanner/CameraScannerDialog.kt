package com.example.freshcook.presentation.scanner

import android.Manifest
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.freshcook.R
import com.example.freshcook.di.HardwareDependencies
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.usecase.ScanProductCodeUseCase
import com.example.freshcook.presentation.common.CameraPermissionAction
import com.example.freshcook.presentation.common.cameraPermissionAction
import com.example.freshcook.presentation.common.hasCameraPermission
import com.example.freshcook.presentation.common.openCameraSettings
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookDialogSurface
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/** Displays the camera scanner dialog and forwards user actions. */
@Composable
fun CameraScannerDialog(
    onDismiss: () -> Unit,
    onCode: (String) -> Unit,
) {
    val texts = LocalResources.current
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current

    var denied by rememberSaveable { mutableStateOf(false) }
    var requested by rememberSaveable { mutableStateOf(false) }
    var action by remember { mutableStateOf(cameraPermissionAction(context, denied)) }
    var permissionError by rememberSaveable { mutableStateOf<String?>(null) }
    val permission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
            denied = !allowed
            action = cameraPermissionAction(context, denied)
        }
    val requestPermission = {
        permissionError = null
        requested = true
        try {
            permission.launch(Manifest.permission.CAMERA)
        } catch (_: Exception) {
            denied = true
            action = cameraPermissionAction(context, denied)
            permissionError = texts.getString(R.string.ne_udalos_zaprosit_razreshenie_2)
        }
    }
    LaunchedEffect(action, requested) {
        if (action == CameraPermissionAction.REQUEST && !requested) requestPermission()
    }
    DisposableEffect(lifecycle, context) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    if (action == CameraPermissionAction.OPEN_CAMERA && !hasCameraPermission(context)) denied = true
                    if (hasCameraPermission(context)) denied = false
                    action = cameraPermissionAction(context, denied)
                }
            }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }
    FreshCookDialogSurface(
        onDismiss = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        showBorder = false,
    ) { compactHeight ->
        Column(verticalArrangement = Arrangement.spacedBy(if (compactHeight) 8.dp else 12.dp)) {
            Text(texts.getString(R.string.scanning), style = MaterialTheme.typography.titleLarge)
            when (action) {
                CameraPermissionAction.OPEN_CAMERA -> {
                    CameraBarcodePreview(onCode = onCode, compactHeight = compactHeight)
                }

                CameraPermissionAction.UNAVAILABLE -> {
                    Text(texts.getString(R.string.na_ustroystve_net_dostupnoy))
                }

                CameraPermissionAction.EXPLAIN_AND_REQUEST -> {
                    Text(texts.getString(R.string.kamera_nuzhna_dlya_skanirovaniya))
                    FreshCookButton(texts.getString(R.string.razreshit_kameru), requestPermission, Modifier.fillMaxWidth())
                }

                CameraPermissionAction.OPEN_SETTINGS -> {
                    Text(texts.getString(R.string.dostup_k_kamere_zapreschyon))
                    FreshCookButton(
                        texts.getString(R.string.permission_settings),
                        {
                            if (!openCameraSettings(context)) permissionError = texts.getString(R.string.ne_udalos_otkryt_nastroyki)
                        },
                        Modifier.fillMaxWidth(),
                        style = FreshCookButtonStyle.SECONDARY,
                    )
                }

                CameraPermissionAction.REQUEST -> {
                    Text(texts.getString(R.string.ozhidaem_razreshenie_na_kameru))
                }
            }
            permissionError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            FreshCookButton(
                texts.getString(R.string.manual_input),
                onDismiss,
                Modifier.fillMaxWidth(),
                style = FreshCookButtonStyle.SECONDARY,
            )
        }
    }
}

@Composable
private fun CameraBarcodePreview(
    onCode: (String) -> Unit,
    compactHeight: Boolean,
) {
    val texts = LocalResources.current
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
    LifecycleResumeEffect(previewView, lifecycleOwner = lifecycle) {
        camera = null
        torch = false
        error = null
        val executor = ContextCompat.getMainExecutor(context)
        val future = runCatching { ProcessCameraProvider.getInstance(context) }.getOrNull()
        if (future == null) {
            error = texts.getString(R.string.ne_udalos_zapustit_kameru)
            return@LifecycleResumeEffect onPauseOrDispose {}
        }
        val preview =
            runCatching {
                Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
            }.getOrNull()
        if (preview == null) {
            error = texts.getString(R.string.ne_udalos_podgotovit_kameru)
            return@LifecycleResumeEffect onPauseOrDispose {}
        }
        val session = runCatching { factory.create { error = it } }.getOrNull()
        if (session == null) {
            error = texts.getString(R.string.ne_udalos_zapustit_raspoznavanie)
            return@LifecycleResumeEffect onPauseOrDispose {}
        }
        val analysis = session.analysis
        var provider: ProcessCameraProvider? = null
        var active = true
        val scanJob =
            scope.launch {
                val result = ScanProductCodeUseCase(session)()
                if (active && lifecycle.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) && result is DomainResult.Success) {
                    latestCode(result.value)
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
                        error = texts.getString(R.string.na_ustroystve_net_dostupnoy_2)
                    } else {
                        camera = available.bindToLifecycle(lifecycle, selector, preview, analysis)
                    }
                } catch (_: Exception) {
                    error = texts.getString(R.string.ne_udalos_zapustit_kameru)
                }
            }
        }, executor)
        onPauseOrDispose {
            active = false
            scanJob.cancel()
            runCatching { camera?.cameraControl?.enableTorch(false) }
            runCatching { provider?.unbind(preview, analysis) }
            runCatching { session.close() }
            camera = null
            torch = false
        }
    }
    Box(Modifier.fillMaxWidth().height(if (compactHeight) 150.dp else 260.dp).clip(RoundedCornerShape(12.dp))) {
        AndroidView(factory = { previewView }, modifier = Modifier.matchParentSize())
        Box(
            Modifier
                .align(
                    Alignment.Center,
                ).width(190.dp)
                .height(if (compactHeight) 90.dp else 150.dp)
                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
        )
    }
    Text(texts.getString(R.string.navedi_kameru_na_qr), style = MaterialTheme.typography.bodyMedium)
    if (lowLight == true) Text(texts.getString(R.string.malo_sveta_poprobuy_vklyuchit), style = MaterialTheme.typography.bodySmall)
    if (camera?.cameraInfo?.hasFlashUnit() == true) {
        FreshCookButton(
            if (torch) texts.getString(R.string.vyklyuchit_fonarik) else texts.getString(R.string.vklyuchit_fonarik),
            {
                val desired = !torch
                val currentCamera = camera
                try {
                    val future = currentCamera?.cameraControl?.enableTorch(desired)
                    future?.addListener({
                        if (camera === currentCamera) {
                            try {
                                future.get()
                                torch = desired
                            } catch (_: Exception) {
                                error = texts.getString(R.string.fonarik_nedostupen)
                            }
                        }
                    }, ContextCompat.getMainExecutor(context))
                } catch (_: Exception) {
                    error = texts.getString(R.string.fonarik_nedostupen)
                }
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
            lowLight = null
            observe().catch { emit(null) }.collect { lowLight = it }
        }
    }
    return lowLight
}
