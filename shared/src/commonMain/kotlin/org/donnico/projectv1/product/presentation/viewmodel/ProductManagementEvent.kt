package org.donnico.projectv1.product.presentation.viewmodel

import org.donnico.projectv1.product.domain.model.Product

sealed interface ProductManagementEvent {
    data class EditClicked(val product: Product) : ProductManagementEvent
    data class BarcodeChanged(val value: String) : ProductManagementEvent
    data class NameChanged(val value: String) : ProductManagementEvent
    data class DescriptionChanged(val value: String) : ProductManagementEvent
    data class PriceChanged(val value: String) : ProductManagementEvent
    data class CostPriceChanged(val value: String) : ProductManagementEvent
    data class StockChanged(val value: String) : ProductManagementEvent
    data class MinStockChanged(val value: String) : ProductManagementEvent
    data object SaveClicked : ProductManagementEvent
    data object FormDismissed : ProductManagementEvent
    data class DeleteClicked(val productId: String) : ProductManagementEvent
}
