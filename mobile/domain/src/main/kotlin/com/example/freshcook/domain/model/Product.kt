package com.example.freshcook.domain.model

/** Domain product information independent of stock quantities and storage implementation. */
data class Product(
    val id: String,
    val name: String,
    val categoryId: String? = null,
    val gtin: String? = null,
    val imageUrl: String? = null,
    val customImageUri: String? = null,
)
