package com.example.freshcook.domain.model

data class Product(
    val id: String,
    val name: String,
    val categoryId: String? = null,
    val gtin: String? = null,
    val imageUrl: String? = null,
    val customImageUri: String? = null,
)
