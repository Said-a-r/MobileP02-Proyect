package org.donnico.projectv1.sales.domain.model

data class Sale(
    val id: String,
    val timestamp: Long,
    val sellerUsername: String,
    val items: List<SaleItem>,
    val subtotal: Double,
    val discountAmount: Double,
    val total: Double,
    val paymentMethod: PaymentMethod
)
