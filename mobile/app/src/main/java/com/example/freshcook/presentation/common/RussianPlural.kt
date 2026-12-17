package com.example.freshcook.presentation.common

/** Согласование существительного с целым числом: 1, 2–4, 5–20, 21, ... */
fun russianPlural(
    count: Int,
    one: String,
    few: String,
    many: String,
): String {
    val normalized = kotlin.math.abs(count)
    val lastHundred = normalized % 100
    val lastTen = normalized % 10
    return when {
        lastHundred in 11..14 -> many
        lastTen == 1 -> one
        lastTen in 2..4 -> few
        else -> many
    }
}
