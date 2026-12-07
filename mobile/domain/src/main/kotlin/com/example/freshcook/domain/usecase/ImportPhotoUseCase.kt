package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.repository.PhotoStore

class ImportPhotoUseCase(
    private val store: PhotoStore,
) {
    suspend operator fun invoke(source: String): String = store.importPhoto(source)
}
