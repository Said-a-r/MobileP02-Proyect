package org.donnico.projectv1.sales.domain.model

sealed interface DiscountType {
    data object None : DiscountType
    data class Percentage(val value: Double) : DiscountType
}
