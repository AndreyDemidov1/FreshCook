package com.example.freshcook.domain.scanner

sealed interface ScanResult {
    data class Detected(
        val code: String,
    ) : ScanResult

    data object PermissionDenied : ScanResult

    data object Cancelled : ScanResult

    data object Unreadable : ScanResult
}

/** Контракт сканирования; Domain не зависит от Android и конкретного SDK. */
fun interface CodeScanner {
    suspend fun scan(): ScanResult
}
