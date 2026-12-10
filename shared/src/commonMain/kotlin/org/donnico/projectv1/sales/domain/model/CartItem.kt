package org.donnico.projectv1.sales.domain.model

import org.donnico.projectv1.product.domain.model.Product

data class CartItem(
    val product: Product,
    val quantity: Long,
    val unitPrice: Double = product.price
) {
    val subtotal: Double
        get() = unitPrice * quantity
}
