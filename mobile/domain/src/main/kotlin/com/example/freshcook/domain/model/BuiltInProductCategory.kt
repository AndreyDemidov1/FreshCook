package com.example.freshcook.domain.model

/** Локальные категории. ID не являются UUID категорий Supabase. */
data class BuiltInProductCategory(
    val id: String,
    val name: String,
)

object BuiltInProductCategories {
    val entries: List<BuiltInProductCategory> =
        listOf(
            BuiltInProductCategory("local:dairy", "Молочные продукты"),
            BuiltInProductCategory("local:vegetables", "Овощи"),
            BuiltInProductCategory("local:fruit", "Фрукты"),
            BuiltInProductCategory("local:meat", "Мясо и птица"),
            BuiltInProductCategory("local:fish", "Рыба"),
            BuiltInProductCategory("local:grains", "Крупы"),
            BuiltInProductCategory("local:bakery", "Выпечка"),
            BuiltInProductCategory("local:drinks", "Напитки"),
            BuiltInProductCategory("local:other", "Другое"),
        )

    fun nameOf(id: String?): String = entries.firstOrNull { it.id == id }?.name ?: "Без категории"
}
