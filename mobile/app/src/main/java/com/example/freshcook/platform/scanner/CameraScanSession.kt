package com.example.freshcook.platform.scanner

import androidx.camera.core.ImageAnalysis
import com.example.freshcook.domain.scanner.CodeScanner

/** Platform scanner contract with a CameraX analysis use case and explicit resource cleanup. */
interface CameraScanSession : CodeScanner {
    val analysis: ImageAnalysis

    /** Closes the scanner session and releases its resources. */
    fun close()
}

/** Creates independent camera analysis sessions with an error callback. */
fun interface CameraScanSessionFactory {
    /** Creates a camera scanning session with the supplied error callback. */
    fun create(onError: (String) -> Unit): CameraScanSession
}
