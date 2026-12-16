package com.example.freshcook.presentation.media

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshcook.domain.usecase.ImportPhotoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Image reference used by the photo editor before the surrounding form is saved. */
internal data class PhotoDraft(
    val initialized: Boolean = false,
    val imageUri: String? = null,
    val busy: Boolean = false,
    val error: String? = null,
)

/** Manages photo editor UI state and delegates operations to domain use cases. */
@HiltViewModel
internal class PhotoEditorViewModel
    @Inject
    constructor(
        private val savedState: SavedStateHandle,
        private val importPhoto: ImportPhotoUseCase,
    ) : ViewModel() {
        private val _state =
            MutableStateFlow(
                PhotoDraft(savedState["initialized"] ?: false, savedState["imageUri"]),
            )
        val state = _state.asStateFlow()

        /** Initializes the draft with the existing image reference. */
        fun initialize(initialUri: String?) {
            if (!_state.value.initialized) updateImage(initialUri)
        }

        /** Imports the selected image and updates the photo draft. */
        fun selectPhoto(
            source: String,
            onFinished: () -> Unit = {},
        ) {
            if (_state.value.busy) {
                onFinished()
                return
            }
            _state.value = _state.value.copy(busy = true, error = null)
            viewModelScope.launch {
                try {
                    updateImage(importPhoto(source))
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    _state.value = _state.value.copy(error = "Не удалось прочитать фотографию. Выбери другое изображение.")
                } finally {
                    onFinished()
                    _state.value = _state.value.copy(busy = false)
                }
            }
        }

        /** Clears the photo editor error state. */
        fun clearError() {
            _state.value = _state.value.copy(error = null)
        }

        /** Removes the current image from the photo draft. */
        fun remove() {
            if (!_state.value.busy) updateImage(null)
        }

        private fun updateImage(uri: String?) {
            savedState["imageUri"] = uri
            savedState["initialized"] = true
            _state.value = _state.value.copy(initialized = true, imageUri = uri, error = null)
        }
    }
