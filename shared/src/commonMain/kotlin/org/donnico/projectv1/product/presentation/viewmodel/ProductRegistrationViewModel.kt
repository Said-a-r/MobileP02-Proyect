package org.donnico.projectv1.product.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.core.format.parseBolivianAmount
import org.donnico.projectv1.product.domain.usecase.SaveProductUseCase
import org.donnico.projectv1.product.domain.usecase.FindProductByBarcodeUseCase
import org.donnico.projectv1.product.domain.model.ProductSearchResult
import org.donnico.projectv1.product.presentation.state.ProductRegistrationState

class ProductRegistrationViewModel(
    private val saveProduct: SaveProductUseCase,
    private val findProductByBarcode: FindProductByBarcodeUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ProductRegistrationState())
    val state = _state.asStateFlow()

    fun onEvent(event: ProductRegistrationEvent) {
        when (event) {
            is ProductRegistrationEvent.BarcodeChanged -> _state.value = _state.value.copy(
                barcode = event.value,
                message = null
            )

            is ProductRegistrationEvent.BarcodeScanned -> {
                val barcode = event.value.trim().replace(" ", "")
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

    @OptIn(ExperimentalUuidApi::class)
    private fun saveProduct() {
        val currentState = _state.value
        val name = currentState.name.trim()
        val price = parseBolivianAmount(currentState.price)

        val validationMessage = when {
            currentState.barcode.isBlank() -> "Primero escanea un codigo de barras"
            name.isBlank() -> "Ingresa el nombre del producto"
            price == null || price <= 0 -> "Ingresa un precio valido"
            else -> null
        }
        if (validationMessage != null || currentState.isSaving || currentState.isSaved) {
            if (validationMessage != null) _state.value = currentState.copy(message = validationMessage)
            return
        }
        val validPrice = price ?: return

        viewModelScope.launch {
            _state.value = currentState.copy(isSaving = true, message = null)
            try {
                when (val result = findProductByBarcode(currentState.barcode)) {
                    is ProductSearchResult.Found -> {
                        _state.value = currentState.copy(message = "Este código ya está registrado")
                        return@launch
                    }
                    is ProductSearchResult.Error -> {
                        _state.value = currentState.copy(message = result.message)
                        return@launch
                    }
                    else -> Unit
                }
                saveProduct(
                    Product(
                        id = "product-${Uuid.random()}",
                        barcode = currentState.barcode,
                        name = name,
                        description = "Producto agregado manualmente",
                        price = validPrice,
                        costPrice = 0.0,
                        stock = 0,
                        minStock = 3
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
