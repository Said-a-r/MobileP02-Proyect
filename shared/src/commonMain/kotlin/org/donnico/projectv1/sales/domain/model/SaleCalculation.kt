package org.donnico.projectv1.sales.domain.model

data class SaleCalculation(
    val subtotal: Double,
    val discountAmount: Double,
    val total: Double
)
