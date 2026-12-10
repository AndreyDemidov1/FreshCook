package com.example.freshcook.presentation.common

import com.example.freshcook.domain.common.DomainError

/** Тексты ошибок переводятся только на границе с Presentation. */
fun DomainError.userMessage(): String =
    when (this) {
        is DomainError.InvalidInput -> reason
        is DomainError.NotFound -> "Данные не найдены"
        is DomainError.ClarificationRequired -> "Уточни количество или единицу для ингредиента «$ingredient»: $reason"
        DomainError.Offline -> "Нет подключения к интернету. Сохранённые данные доступны офлайн."
        DomainError.RequestTimeout -> "Сервер не ответил вовремя. Повтори попытку."
        DomainError.AuthenticationRequired -> "Войди в аккаунт и повтори запрос."
        DomainError.EmailNotConfirmed -> "Подтверди электронную почту перед входом."
        DomainError.RateLimited -> "Слишком много запросов. Повтори попытку позднее."
        is DomainError.ExternalFailure -> reason
        is DomainError.StorageFailure -> "Ошибка локального хранения: $reason"
        is DomainError.Conflict -> reason
        DomainError.CameraPermissionDenied -> "Нет доступа к камере"
        DomainError.ScanCancelled -> "Сканирование отменено"
        DomainError.ScanUnreadable -> "Не удалось прочитать код"
    }
