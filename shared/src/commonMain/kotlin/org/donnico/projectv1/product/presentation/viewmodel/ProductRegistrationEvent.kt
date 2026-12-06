package org.donnico.projectv1.product.presentation.viewmodel

sealed interface ProductRegistrationEvent {
    data class BarcodeChanged(val value: String) : ProductRegistrationEvent
    data class BarcodeScanned(val value: String) : ProductRegistrationEvent
    data class NameChanged(val value: String) : ProductRegistrationEvent
    data class PriceChanged(val value: String) : ProductRegistrationEvent
    data object SaveRequested : ProductRegistrationEvent
    data object ScanAnotherCodeRequested : ProductRegistrationEvent
}
