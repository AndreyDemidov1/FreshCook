package com.example.freshcook.presentation.media

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.freshcook.di.HardwareDependencies
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookCatalogImage
import com.example.freshcook.presentation.ui.components.FreshCookDetailImageScale
import com.example.freshcook.presentation.ui.components.FreshCookDialog
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.File

class PhotoEditorState(
    val imageUri: String?,
    val busy: Boolean,
    val error: String?,
    val pick: () -> Unit,
    val capture: () -> Unit,
    val remove: () -> Unit,
)

/** Launchers live at screen scope, not in a disposable LazyColumn item. */
@Composable
fun rememberPhotoEditor(
    key: String,
    initialUri: String?,
): PhotoEditorState {
    if (LocalInspectionMode.current) return PhotoEditorState(initialUri, false, null, {}, {}, {})
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val importPhotoUseCase =
        remember(context) {
            EntryPointAccessors.fromApplication(context.applicationContext, HardwareDependencies::class.java).importPhoto()
        }
    var imageUri by rememberSaveable(key) { mutableStateOf(initialUri) }
    var capturePath by rememberSaveable(key) { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by rememberSaveable(key) { mutableStateOf<String?>(null) }

    fun importPhoto(
        uri: Uri,
        temporary: File? = null,
    ) {
        busy = true
        error = null
        scope.launch {
            try {
                imageUri = importPhotoUseCase(uri.toString())
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "Не удалось прочитать фотографию. Выбери другое изображение."
            } finally {
                temporary?.delete()
                busy = false
            }
        }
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
            error = "Камера недоступна. Можно выбрать фото из галереи."
        }
    }
    val permission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) launchCamera() else error = "Нет разрешения на камеру. Разреши доступ в настройках или выбери фото."
        }
    return PhotoEditorState(
        imageUri,
        busy || capturePath != null,
        error,
        pick = {
            error = null
            try {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            } catch (_: Exception) {
                error = "Не удалось открыть галерею"
            }
        },
        capture = {
            error = null
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchCamera()
            } else {
                permission.launch(Manifest.permission.CAMERA)
            }
        },
        remove = {
            imageUri = null
            error = null
        },
    )
}

@Composable
fun PhotoEditorField(
    state: PhotoEditorState,
    fallbackImage: String? = null,
    enabled: Boolean = true,
    title: String = "Фотография",
    removeDescription: String = "Фотография будет удалена из карточки после сохранения изменений.",
) {
    val available = enabled && !state.busy
    var confirmRemove by rememberSaveable(state.imageUri) { mutableStateOf(false) }
    if (confirmRemove && state.imageUri != null && available) {
        FreshCookDialog(
            title = "Удалить фотографию?",
            confirmText = "Удалить",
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
                    "После сохранения восстановится фотография из каталога."
                },
            )
            Text("Исходный файл в галерее не изменится.")
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        FreshCookCatalogImage(
            imageUrl = state.imageUri ?: fallbackImage,
            contentDescription = "Фотография",
            modifier = Modifier.fillMaxWidth().height(200.dp),
            contentScale = FreshCookDetailImageScale,
            imagePadding = 8.dp,
            placeholderTint = MaterialTheme.colorScheme.primary,
            allowFullscreen = true,
        )
        FreshCookButton("Сделать фото", state.capture, Modifier.fillMaxWidth(), enabled = available, style = FreshCookButtonStyle.SECONDARY)
        FreshCookButton(
            "Выбрать из галереи",
            state.pick,
            Modifier.fillMaxWidth(),
            enabled = available,
            style = FreshCookButtonStyle.SECONDARY,
        )
        if (state.imageUri != null) {
            FreshCookButton("Удалить своё фото", {
                confirmRemove = true
            }, Modifier.fillMaxWidth(), enabled = available, style = FreshCookButtonStyle.SECONDARY)
        }
        if (state.busy) Text("Обработка фотографии…", style = MaterialTheme.typography.bodySmall)
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }
}
