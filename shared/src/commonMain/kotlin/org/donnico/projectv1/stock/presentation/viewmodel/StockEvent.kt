package org.donnico.projectv1.stock.presentation.viewmodel

import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.stock.domain.model.StockGender

sealed interface StockEvent {
    /** La pantalla se muestra: recarga productos para ver el stock real de Room. */
    data object ScreenShown : StockEvent
    data class SearchQueryChanged(val query: String) : StockEvent
    data class ProductSelected(val product: Product) : StockEvent
    data object ProductCleared : StockEvent
    data class GenderSelected(val gender: StockGender) : StockEvent
    data class SizeSelected(val size: String) : StockEvent
    data class QuantityChanged(val value: String) : StockEvent
    data object QuantityIncremented : StockEvent
    data object QuantityDecremented : StockEvent
    data object SubmitClicked : StockEvent
    data object DismissMessageClicked : StockEvent
}
