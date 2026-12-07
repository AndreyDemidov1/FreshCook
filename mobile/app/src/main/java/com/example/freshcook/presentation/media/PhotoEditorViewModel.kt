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

internal data class PhotoDraft(
    val initialized: Boolean = false,
    val imageUri: String? = null,
    val busy: Boolean = false,
    val error: String? = null,
)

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

        fun initialize(initialUri: String?) {
            if (!_state.value.initialized) updateImage(initialUri)
        }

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

        fun clearError() {
            _state.value = _state.value.copy(error = null)
        }

        fun remove() {
            if (!_state.value.busy) updateImage(null)
        }

        private fun updateImage(uri: String?) {
            savedState["imageUri"] = uri
            savedState["initialized"] = true
            _state.value = _state.value.copy(initialized = true, imageUri = uri, error = null)
        }
    }
