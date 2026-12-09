package org.donnico.projectv1.sales.presentation.viewmodel

import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.domain.model.DiscountType
import org.donnico.projectv1.sales.domain.model.PaymentMethod

data class SalesState(
    val searchQuery: String = "",
    val availableProducts: List<Product> = emptyList(),
    val filteredProducts: List<Product> = emptyList(),
    val cartItems: List<CartItem> = emptyList(),
    val discountType: DiscountType = DiscountType.None,
    val discountInput: String = "",
    val subtotal: Double = 0.0,
    val discountAmount: Double = 0.0,
    val total: Double = 0.0,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val saleSuccess: Boolean = false,
    val lastCompletedTotal: Double? = null,
    val lastCompletedPaymentMethod: PaymentMethod? = null
)
