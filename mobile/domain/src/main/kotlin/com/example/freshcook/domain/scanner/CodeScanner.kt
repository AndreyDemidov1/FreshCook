package com.example.freshcook.domain.scanner

sealed interface ScanResult {
    data class Detected(
        val code: String,
    ) : ScanResult

    data object PermissionDenied : ScanResult

    data object Cancelled : ScanResult

    data object Unreadable : ScanResult
}

/** CameraX/ML Kit подключатся только в Data; Domain не знает о камере Android. */
fun interface CodeScanner {
    suspend fun scan(): ScanResult
}
