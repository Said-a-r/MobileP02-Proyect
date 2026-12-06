package org.donnico.projectv1.product.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.domain.usecase.SaveProductUseCase
import org.donnico.projectv1.product.presentation.state.ProductRegistrationState

class ProductRegistrationViewModel(
    private val saveProduct: SaveProductUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ProductRegistrationState())
    val state = _state.asStateFlow()

    fun onEvent(event: ProductRegistrationEvent) {
        when (event) {
            is ProductRegistrationEvent.BarcodeScanned -> {
                val barcode = event.value.trim()
                if (barcode.isNotBlank()) {
                    _state.value = ProductRegistrationState(
                        barcode = barcode,
                        isCameraScanning = false
                    )
                }
            }

            is ProductRegistrationEvent.NameChanged -> _state.value = _state.value.copy(
                name = event.value,
                message = null,
                isSaved = false
            )

            is ProductRegistrationEvent.PriceChanged -> _state.value = _state.value.copy(
                price = event.value,
                message = null,
                isSaved = false
            )

            ProductRegistrationEvent.SaveRequested -> saveProduct()
            ProductRegistrationEvent.ScanAnotherCodeRequested -> _state.value = ProductRegistrationState()
        }
    }

    private fun saveProduct() {
        val currentState = _state.value
        val name = currentState.name.trim()
        val price = currentState.price.replace(',', '.').toDoubleOrNull()

        val validationMessage = when {
            currentState.barcode.isBlank() -> "Primero escanea un codigo de barras"
            name.isBlank() -> "Ingresa el nombre del producto"
            price == null || price < 0 -> "Ingresa un precio valido"
            else -> null
        }
        if (validationMessage != null || currentState.isSaving) {
            if (validationMessage != null) _state.value = currentState.copy(message = validationMessage)
            return
        }
        val validPrice = price ?: return

        viewModelScope.launch {
            _state.value = currentState.copy(isSaving = true, message = null)
            try {
                saveProduct(
                    Product(
                        id = "product-${currentState.barcode}",
                        barcode = currentState.barcode,
                        name = name,
                        description = "Producto agregado manualmente",
                        price = validPrice,
                        costPrice = 0.0,
                        stock = 0,
                        minStock = 0
                    )
                )
                _state.value = currentState.copy(
                    name = name,
                    isSaving = false,
                    isSaved = true,
                    message = "Producto agregado al catalogo"
                )
            } catch (_: Exception) {
                _state.value = currentState.copy(
                    isSaving = false,
                    message = "No se pudo agregar el producto"
                )
            }
        }
    }
}
