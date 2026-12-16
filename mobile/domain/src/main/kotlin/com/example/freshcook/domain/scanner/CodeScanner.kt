package com.example.freshcook.domain.scanner

/** All possible outcomes of a barcode scanning attempt. */
sealed interface ScanResult {
    /** Represents a successfully detected barcode. */
    data class Detected(
        val code: String,
    ) : ScanResult

    /** Represents a scan blocked by missing camera permission. */
    data object PermissionDenied : ScanResult

    /** Represents a cancelled scan. */
    data object Cancelled : ScanResult

    /** Represents a scan that produced no readable barcode. */
    data object Unreadable : ScanResult
}

/** Контракт сканирования; Domain не зависит от Android и конкретного SDK. */
fun interface CodeScanner {
    /** Performs a barcode scan and returns its outcome. */
    suspend fun scan(): ScanResult
}
