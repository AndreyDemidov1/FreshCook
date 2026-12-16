package com.example.freshcook.platform.scanner

import android.content.Context
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.core.content.ContextCompat
import com.example.freshcook.domain.common.expandedUpcE
import com.example.freshcook.domain.common.scannedProductGtin
import com.example.freshcook.domain.scanner.ScanResult
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.CompletableDeferred

/** Camera analysis session backed by ML Kit barcode recognition. */
@androidx.annotation.OptIn(ExperimentalGetImage::class)
class MlKitCameraScanSession(
    context: Context,
    onError: (String) -> Unit,
) : CameraScanSession {
    private val executor = ContextCompat.getMainExecutor(context)
    private val options =
        BarcodeScannerOptions
            .Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E,
                Barcode.FORMAT_ITF,
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_QR_CODE,
                Barcode.FORMAT_DATA_MATRIX,
            ).build()
    private val scanner = BarcodeScanning.getClient(options)
    private val result = CompletableDeferred<ScanResult>()
    private var active = true
    override val analysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()

    init {
        analysis.setAnalyzer(executor) { frame ->
            val image = frame.image
            if (!active || result.isCompleted || image == null) {
                frame.close()
            } else {
                try {
                    scanner
                        .process(InputImage.fromMediaImage(image, frame.imageInfo.rotationDegrees))
                        .addOnSuccessListener(executor) { codes ->
                            if (active && !result.isCompleted && codes.isNotEmpty()) {
                                val gtin =
                                    codes.firstNotNullOfOrNull { code ->
                                        code.rawValue?.let { raw ->
                                            if (code.format == Barcode.FORMAT_UPC_E) expandedUpcE(raw) else scannedProductGtin(raw)
                                        }
                                    }
                                if (gtin != null) {
                                    result.complete(ScanResult.Detected(gtin))
                                } else {
                                    onError("Код распознан, но не содержит поддерживаемого GTIN")
                                }
                            }
                        }.addOnFailureListener(executor) {
                            if (active) onError("Не удалось распознать код. Попробуй ещё раз.")
                        }.addOnCompleteListener(executor) { frame.close() }
                } catch (_: Exception) {
                    frame.close()
                    if (active) onError("Не удалось обработать кадр")
                }
            }
        }
    }

    /** Performs a barcode scan and returns its outcome. */
    override suspend fun scan(): ScanResult = result.await()

    /** Closes the scanner session and releases its resources. */
    override fun close() {
        active = false
        analysis.clearAnalyzer()
        result.complete(ScanResult.Cancelled)
        scanner.close()
    }
}
