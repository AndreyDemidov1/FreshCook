package com.example.freshcook.platform.scanner

import androidx.camera.core.ImageAnalysis
import com.example.freshcook.domain.scanner.CodeScanner

interface CameraScanSession : CodeScanner {
    val analysis: ImageAnalysis

    fun close()
}

fun interface CameraScanSessionFactory {
    fun create(onError: (String) -> Unit): CameraScanSession
}
