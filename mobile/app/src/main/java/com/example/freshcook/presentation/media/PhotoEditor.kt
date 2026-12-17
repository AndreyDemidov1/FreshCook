package com.example.freshcook.presentation.media

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.freshcook.R
import com.example.freshcook.presentation.common.CameraPermissionAction
import com.example.freshcook.presentation.common.cameraPermissionAction
import com.example.freshcook.presentation.common.openCameraSettings
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookCatalogImage
import com.example.freshcook.presentation.ui.components.FreshCookDetailImageScale
import com.example.freshcook.presentation.ui.components.FreshCookDialog
import java.io.File

/** Observable draft image and import status used by the photo editor. */
class PhotoEditorState(
    val imageUri: String?,
    val busy: Boolean,
    val error: String?,
    val pick: () -> Unit,
    val capture: () -> Unit,
    val remove: () -> Unit,
    val openSettings: (() -> Unit)? = null,
)

/** Launchers live at screen scope, not in a disposable LazyColumn item. */
@Composable
fun rememberPhotoEditor(
    key: String,
    initialUri: String?,
): PhotoEditorState {
    val texts = LocalResources.current
    if (LocalInspectionMode.current) return PhotoEditorState(initialUri, false, null, {}, {}, {})
    val context = LocalContext.current
    val vm: PhotoEditorViewModel = hiltViewModel(key = "photo-editor-$key")
    val draft by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(vm, initialUri) { vm.initialize(initialUri) }
    var capturePath by rememberSaveable(key) { mutableStateOf<String?>(null) }
    var error by rememberSaveable(key) { mutableStateOf<String?>(null) }
    var denied by rememberSaveable(key) { mutableStateOf(false) }
    var settingsNeeded by rememberSaveable(key) { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val action = cameraPermissionAction(context, denied)
        if (action == CameraPermissionAction.OPEN_CAMERA) {
            if (denied) error = null
            denied = false
        }
        settingsNeeded = action == CameraPermissionAction.OPEN_SETTINGS
    }

    fun importPhoto(
        uri: Uri,
        temporary: File? = null,
    ) {
        error = null
        vm.selectPhoto(uri.toString()) { temporary?.delete() }
    }
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) importPhoto(uri)
        }
    val camera =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            val file = capturePath?.let(::File)
            capturePath = null
            if (success && file != null && file.length() > 0) {
                importPhoto(Uri.fromFile(file), file)
            } else {
                file?.delete()
            }
        }
    val launchCamera: () -> Unit = {
        var file: File? = null
        try {
            val directory = File(context.cacheDir, "capture").apply { mkdirs() }
            val target = File.createTempFile("photo_", ".jpg", directory)
            file = target
            capturePath = target.absolutePath
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.photos", target)
            camera.launch(uri)
        } catch (_: Exception) {
            file?.delete()
            capturePath = null
            error = texts.getString(R.string.kamera_nedostupna_mozhno_vybrat)
        }
    }
    val permission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            denied = !granted
            settingsNeeded = cameraPermissionAction(context, denied) == CameraPermissionAction.OPEN_SETTINGS
            if (granted) {
                launchCamera()
            } else {
                error = texts.getString(R.string.kamera_nuzhna_dlya_syomki)
            }
        }
    return PhotoEditorState(
        if (draft.initialized) draft.imageUri else initialUri,
        draft.busy || capturePath != null || !draft.initialized,
        error ?: draft.error,
        pick = {
            error = null
            vm.clearError()
            try {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            } catch (_: Exception) {
                error = texts.getString(R.string.ne_udalos_otkryt_galereyu)
            }
        },
        capture = {
            error = null
            vm.clearError()
            when (cameraPermissionAction(context, denied)) {
                CameraPermissionAction.OPEN_CAMERA -> {
                    launchCamera()
                }

                CameraPermissionAction.UNAVAILABLE -> {
                    error = texts.getString(R.string.kamera_nedostupna_mozhno_vybrat)
                }

                CameraPermissionAction.OPEN_SETTINGS -> {
                    settingsNeeded = true
                    error = texts.getString(R.string.dostup_k_kamere_zapreschyon)
                }

                CameraPermissionAction.REQUEST,
                CameraPermissionAction.EXPLAIN_AND_REQUEST,
                -> {
                    try {
                        permission.launch(Manifest.permission.CAMERA)
                    } catch (_: Exception) {
                        error = texts.getString(R.string.ne_udalos_zaprosit_razreshenie)
                    }
                }
            }
        },
        remove = {
            vm.remove()
            error = null
        },
        openSettings =
            if (settingsNeeded) {
                {
                    if (!openCameraSettings(context)) error = texts.getString(R.string.ne_udalos_otkryt_nastroyki)
                }
            } else {
                null
            },
    )
}

/** Renders the photo editor field component using the supplied values and callbacks. */
@Composable
fun PhotoEditorField(
    state: PhotoEditorState,
    fallbackImage: String? = null,
    enabled: Boolean = true,
    title: String = "Фотография",
    removeDescription: String = "Фотография будет удалена из карточки после сохранения изменений.",
) {
    val texts = LocalResources.current
    val available = enabled && !state.busy
    var confirmRemove by rememberSaveable(state.imageUri) { mutableStateOf(false) }
    if (confirmRemove && state.imageUri != null && available) {
        FreshCookDialog(
            title = texts.getString(R.string.udalit_fotografiyu),
            confirmText = texts.getString(R.string.delete),
            onDismiss = { confirmRemove = false },
            onConfirm = {
                confirmRemove = false
                state.remove()
            },
        ) {
            Text(
                if (fallbackImage.isNullOrBlank()) {
                    removeDescription
                } else {
                    texts.getString(R.string.posle_sokhraneniya_vosstanovitsya_fotografi)
                },
            )
            Text(texts.getString(R.string.iskhodnyy_fayl_v_galeree))
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        FreshCookCatalogImage(
            imageUrl = state.imageUri ?: fallbackImage,
            contentDescription = texts.getString(R.string.photo),
            modifier = Modifier.fillMaxWidth().height(200.dp),
            contentScale = FreshCookDetailImageScale,
            imagePadding = 8.dp,
            placeholderTint = MaterialTheme.colorScheme.primary,
            allowFullscreen = true,
        )
        FreshCookButton(
            texts.getString(R.string.sdelat_foto),
            state.capture,
            Modifier.fillMaxWidth(),
            enabled = available,
            style = FreshCookButtonStyle.SECONDARY,
        )
        FreshCookButton(
            texts.getString(R.string.vybrat_iz_galerei),
            state.pick,
            Modifier.fillMaxWidth(),
            enabled = available,
            style = FreshCookButtonStyle.SECONDARY,
        )
        if (state.imageUri != null) {
            FreshCookButton(texts.getString(R.string.udalit_svoyo_foto), {
                confirmRemove = true
            }, Modifier.fillMaxWidth(), enabled = available, style = FreshCookButtonStyle.SECONDARY)
        }
        state.openSettings?.let { openSettings ->
            FreshCookButton(
                texts.getString(R.string.permission_settings),
                openSettings,
                Modifier.fillMaxWidth(),
                enabled = available,
                style = FreshCookButtonStyle.SECONDARY,
            )
        }
        if (state.busy) Text(texts.getString(R.string.obrabotka_fotografii), style = MaterialTheme.typography.bodySmall)
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }
}
