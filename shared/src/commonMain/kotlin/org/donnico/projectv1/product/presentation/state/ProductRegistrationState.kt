package org.donnico.projectv1.product.presentation.state

data class ProductRegistrationState(
    val barcode: String = "",
    val name: String = "",
    val price: String = "",
    val isCameraScanning: Boolean = true,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val message: String? = null
)
