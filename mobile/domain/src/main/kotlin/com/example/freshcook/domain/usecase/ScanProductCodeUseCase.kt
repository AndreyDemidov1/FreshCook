package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.scanner.CodeScanner
import com.example.freshcook.domain.scanner.ScanResult

/** Сценарий камеры из практики 3; сам Android-сканер реализуется позже в Data. */
class ScanProductCodeUseCase(
    private val scanner: CodeScanner,
) {
    suspend operator fun invoke(): DomainResult<String> =
        when (val result = scanner.scan()) {
            is ScanResult.Detected -> {
                if (result.code.isBlank()) {
                    DomainResult.Failure(
                        DomainError.InvalidInput("code", "Сканер вернул пустой код"),
                    )
                } else {
                    DomainResult.Success(result.code)
                }
            }

            ScanResult.PermissionDenied -> {
                DomainResult.Failure(DomainError.CameraPermissionDenied)
            }

            ScanResult.Cancelled -> {
                DomainResult.Failure(DomainError.ScanCancelled)
            }

            ScanResult.Unreadable -> {
                DomainResult.Failure(DomainError.ScanUnreadable)
            }
        }
}
