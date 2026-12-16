package com.example.freshcook.domain.repository

/** Imports an image reference into durable application storage. */
fun interface PhotoStore {
    /** Imports the source image into application-owned storage and returns its reference. */
    suspend fun importPhoto(source: String): String
}
