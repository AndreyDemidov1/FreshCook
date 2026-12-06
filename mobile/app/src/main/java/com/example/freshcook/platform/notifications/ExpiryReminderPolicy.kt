package com.example.freshcook.platform.notifications

/** Ручная проверка не подавляется историей автоматических напоминаний. */
internal fun shouldPostExpiryReminder(
    manual: Boolean,
    previousSignature: String?,
    currentSignature: String,
): Boolean = manual || previousSignature != currentSignature
