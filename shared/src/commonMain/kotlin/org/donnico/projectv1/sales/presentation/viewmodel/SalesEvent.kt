package org.donnico.projectv1.sales.presentation.viewmodel

import org.donnico.projectv1.product.domain.model.Product

sealed interface SalesEvent {
    data class SearchQueryChanged(val query: String) : SalesEvent
    data class AddProductToCart(val product: Product) : SalesEvent
    data class IncrementCartItem(val productId: String) : SalesEvent
    data class DecrementCartItem(val productId: String) : SalesEvent
    data class RemoveCartItem(val productId: String) : SalesEvent
    data class DiscountTypeSelected(val isPercentage: Boolean) : SalesEvent
    data class DiscountInputChanged(val value: String) : SalesEvent
    data object CheckoutClicked : SalesEvent
    data object CancelSaleClicked : SalesEvent
    data object DismissMessageClicked : SalesEvent
}
