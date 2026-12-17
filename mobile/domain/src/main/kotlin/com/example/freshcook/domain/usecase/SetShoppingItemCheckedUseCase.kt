package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.ShoppingSource
import com.example.freshcook.domain.repository.ShoppingRepository

/** Отметка покупки не изменяет план и не списывает запасы автоматически. */
class SetShoppingItemCheckedUseCase(
    private val repository: ShoppingRepository,
) {
    /** Updates the checked state of the selected shopping item. */
    suspend operator fun invoke(
        id: String,
        checked: Boolean,
    ): DomainResult<Unit> {
        val item =
            repository.getItems().find { it.id == id }
                ?: return DomainResult.Failure(DomainError.NotFound("ShoppingItem", id))
        return when (item.source) {
            ShoppingSource.MANUAL -> repository.setManualChecked(id, checked)
            ShoppingSource.GENERATED -> repository.setGeneratedChecked(id, checked)
        }
    }
}
