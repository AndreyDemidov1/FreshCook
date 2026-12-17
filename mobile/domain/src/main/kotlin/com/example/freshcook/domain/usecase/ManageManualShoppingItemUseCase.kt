package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.common.DomainError
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.MeasurementUnit
import com.example.freshcook.domain.model.ShoppingItem
import com.example.freshcook.domain.model.ShoppingSource
import com.example.freshcook.domain.model.UnitFamily
import com.example.freshcook.domain.repository.ShoppingRepository
import java.math.BigDecimal

/** Supported mutations of manually entered shopping items. */
sealed interface ManualShoppingAction {
    /** Requests saving a manual shopping item. */
    data class Save(
        val id: String,
        val name: String,
        val quantity: BigDecimal,
        val unit: MeasurementUnit,
        val checked: Boolean = false,
    ) : ManualShoppingAction

    /** Requests changing the checked state of a manual shopping item. */
    data class SetChecked(
        val id: String,
        val checked: Boolean,
    ) : ManualShoppingAction

    /** Requests removal of a manual shopping item. */
    data class Remove(
        val id: String,
    ) : ManualShoppingAction
}

/** Изменяет только MANUAL-записи. В автоматические позиции не вмешивается. */
class ManageManualShoppingItemUseCase(
    private val shopping: ShoppingRepository,
) {
    /** Dispatches manual shopping-list actions to the repository. */
    suspend operator fun invoke(action: ManualShoppingAction): DomainResult<Unit> {
        return when (action) {
            is ManualShoppingAction.Save -> {
                if (action.id.isBlank() || action.name.isBlank() || action.quantity.signum() <= 0 ||
                    action.unit.family == UnitFamily.UNRESOLVED
                ) {
                    return DomainResult.Failure(DomainError.InvalidInput("item", "Укажите название, положительное количество и единицу"))
                }
                val previous = shopping.getItems().find { it.id == action.id }
                if (previous != null && previous.source != ShoppingSource.MANUAL) {
                    return DomainResult.Failure(DomainError.Conflict("Нельзя изменять автоматическую позицию"))
                }
                shopping.saveManualItem(
                    ShoppingItem(
                        action.id,
                        action.name.trim(),
                        action.quantity,
                        action.unit,
                        ShoppingSource.MANUAL,
                        action.checked,
                    ),
                )
            }

            is ManualShoppingAction.SetChecked -> {
                when (val check = findManual(action.id)) {
                    is DomainResult.Failure -> check
                    is DomainResult.Success -> shopping.setManualChecked(action.id, action.checked)
                }
            }

            is ManualShoppingAction.Remove -> {
                when (val check = findManual(action.id)) {
                    is DomainResult.Failure -> check
                    is DomainResult.Success -> shopping.deleteManualItem(action.id)
                }
            }
        }
    }

    private suspend fun findManual(id: String): DomainResult<Unit> {
        val item =
            shopping.getItems().find { it.id == id }
                ?: return DomainResult.Failure(DomainError.NotFound("ShoppingItem", id))
        if (item.source != ShoppingSource.MANUAL) {
            return DomainResult.Failure(DomainError.Conflict("Автоматическая позиция защищена от ручного изменения"))
        }
        return DomainResult.Success(Unit)
    }
}
