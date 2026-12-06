package org.donnico.projectv1.scanner.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.donnico.projectv1.product.domain.model.ProductSearchResult
import org.donnico.projectv1.product.domain.usecase.FindProductByBarcodeUseCase
import org.donnico.projectv1.scanner.presentation.state.ProductScannerState

class ProductScannerViewModel(
    private val findProductByBarcode: FindProductByBarcodeUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ProductScannerState())
    val state = _state.asStateFlow()

    fun onEvent(event: ProductScannerEvent) {
        when (event) {
            is ProductScannerEvent.BarcodeChanged -> {
                _state.value = _state.value.copy(
                    barcode = event.value,
                    isCameraScanning = false,
                    product = null,
                    message = null
                )
            }

            is ProductScannerEvent.BarcodeScanned -> {
                _state.value = _state.value.copy(
                    barcode = event.value,
                    isCameraScanning = false,
                    product = null,
                    message = null
                )
                searchProduct(event.value)
            }

            ProductScannerEvent.SearchRequested -> searchProduct()
            ProductScannerEvent.StartCameraScan -> _state.value = ProductScannerState()
        }
    }

    private fun searchProduct(barcodeToSearch: String = _state.value.barcode) {
        if (_state.value.isLoading) return

        viewModelScope.launch {
            _state.value = _state.value.copy(
                barcode = barcodeToSearch,
                isLoading = true,
                isCameraScanning = false,
                product = null,
                message = null
            )

            _state.value = when (val result = findProductByBarcode(barcodeToSearch)) {
                is ProductSearchResult.Found -> ProductScannerState(
                    barcode = barcodeToSearch,
                    isCameraScanning = false,
                    product = result.product
                )

                ProductSearchResult.InvalidBarcode -> ProductScannerState(
                    barcode = barcodeToSearch,
                    isCameraScanning = false,
                    message = "Ingresa un codigo de barras para realizar la consulta"
                )

                ProductSearchResult.NotFound -> ProductScannerState(
                    barcode = barcodeToSearch,
                    isCameraScanning = false,
                    message = "El producto no fue encontrado"
                )

                is ProductSearchResult.Error -> ProductScannerState(
                    barcode = barcodeToSearch,
                    isCameraScanning = false,
                    message = result.message
                )
            }
        }
    }

}
