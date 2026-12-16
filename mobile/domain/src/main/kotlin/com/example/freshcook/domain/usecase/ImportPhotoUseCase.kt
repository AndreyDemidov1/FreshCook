package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.repository.PhotoStore

/** Imports an image reference into durable application storage through the photo-store contract. */
class ImportPhotoUseCase(
    private val store: PhotoStore,
) {
    /** Imports an image reference into durable application storage through the photo-store contract. */
    suspend operator fun invoke(source: String): String = store.importPhoto(source)
}
