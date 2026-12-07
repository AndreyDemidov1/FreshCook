package com.example.freshcook.domain.repository

/** Imports an image reference into durable application storage. */
fun interface PhotoStore {
    suspend fun importPhoto(source: String): String
}
