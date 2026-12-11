package org.donnico.projectv1.reports.domain.model

data class SalesSummary(
    val count: Int = 0,
    val subtotal: Double = 0.0,
    val discounts: Double = 0.0,
    val total: Double = 0.0,
    val pairs: Long = 0L,
)
