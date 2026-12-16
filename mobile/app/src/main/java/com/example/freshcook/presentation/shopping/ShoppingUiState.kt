package com.example.freshcook.presentation.shopping

import com.example.freshcook.domain.model.ShoppingItem

/** State model used to render shopping. */
data class ShoppingUiState(
    val loading: Boolean = true,
    val items: List<ShoppingItem> = emptyList(),
    val busy: Boolean = false,
    val error: String? = null,
    val pendingChecks: Set<String> = emptySet(),
)
