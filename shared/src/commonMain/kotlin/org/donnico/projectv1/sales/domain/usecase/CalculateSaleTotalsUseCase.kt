package org.donnico.projectv1.sales.domain.usecase

import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.domain.model.DiscountType
import org.donnico.projectv1.sales.domain.model.SaleCalculation

class CalculateSaleTotalsUseCase {
    operator fun invoke(cartItems: List<CartItem>, discountType: DiscountType): SaleCalculation {
        val subtotal = cartItems.sumOf { it.subtotal }
        val discountAmount = when (discountType) {
            is DiscountType.None -> 0.0
            is DiscountType.Percentage -> {
                val pct = discountType.value.coerceIn(0.0, 100.0)
                subtotal * (pct / 100.0)
            }
            is DiscountType.Fixed -> {
                discountType.amount.coerceIn(0.0, subtotal)
            }
        }
        val total = (subtotal - discountAmount).coerceAtLeast(0.0)
        return SaleCalculation(
            subtotal = subtotal,
            discountAmount = discountAmount,
            total = total
        )
    }
}
