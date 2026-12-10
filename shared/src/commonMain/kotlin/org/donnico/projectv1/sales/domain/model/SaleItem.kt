package org.donnico.projectv1.sales.domain.model

data class SaleItem(
    val productId: String,
    val productBarcode: String,
    val productName: String,
    val unitPrice: Double,
    val costPrice: Double,
    val quantity: Long,
    val subtotal: Double
)
