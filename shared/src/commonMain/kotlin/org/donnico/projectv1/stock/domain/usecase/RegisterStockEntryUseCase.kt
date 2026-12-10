package org.donnico.projectv1.stock.domain.usecase

import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.stock.domain.model.StockGender
import org.donnico.projectv1.stock.domain.model.StockMovement
import org.donnico.projectv1.stock.domain.repository.StockRepository

class RegisterStockEntryUseCase(
    private val repository: StockRepository
) {
    suspend operator fun invoke(
        movementId: String,
        product: Product,
        quantity: Long,
        gender: StockGender,
        size: String,
        username: String,
        userDisplayName: String,
        timestamp: Long
    ): Result<StockMovement> {
        if (username.isBlank()) {
            return Result.failure(IllegalArgumentException("Usuario no válido"))
        }
        if (quantity <= 0L) {
            return Result.failure(IllegalArgumentException("La cantidad debe ser mayor a cero"))
        }
        if (quantity > MAX_ENTRY_QUANTITY) {
            return Result.failure(
                IllegalArgumentException("La cantidad no puede superar $MAX_ENTRY_QUANTITY pares por entrada")
            )
        }
        if (!gender.isValidSize(size)) {
            return Result.failure(IllegalArgumentException("Talle no válido para ${gender.label}"))
        }

        val movement = StockMovement(
            id = movementId,
            productId = product.id,
            productBarcode = product.barcode,
            productName = product.name,
            quantity = quantity,
            gender = gender,
            size = size,
            username = username,
            userDisplayName = userDisplayName.ifBlank { username },
            timestamp = timestamp
        )

        return repository.registerEntry(movement).map { movement }
    }

    companion object {
        const val MAX_ENTRY_QUANTITY = 10_000L
    }
}
