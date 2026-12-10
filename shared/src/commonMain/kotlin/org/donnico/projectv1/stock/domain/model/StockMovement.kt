package org.donnico.projectv1.stock.domain.model

/**
 * Entrada de stock registrada. La talla y la sección son información del movimiento:
 * el stock del producto sigue siendo un único total (decisión del paso 0 del plan).
 */
data class StockMovement(
    val id: String,
    val productId: String,
    val productBarcode: String,
    val productName: String,
    val quantity: Long,
    val gender: StockGender,
    val size: String,
    val username: String,
    val userDisplayName: String,
    val timestamp: Long
)
