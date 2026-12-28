package org.donnico.projectv1.product.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.core.format.parseBolivianAmount
import org.donnico.projectv1.product.domain.model.ProductUpdateResult
import org.donnico.projectv1.product.domain.repository.ProductRepository
import org.donnico.projectv1.product.domain.usecase.DeleteProductUseCase
import org.donnico.projectv1.product.domain.usecase.ListProductsUseCase
import org.donnico.projectv1.product.domain.usecase.UpdateProductUseCase
import org.donnico.projectv1.product.presentation.state.ProductFormState

data class ProductManagementState(
    val products: List<Product> = emptyList(),
    val search: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val form: ProductFormState? = null,
    val pendingDeleteId: String? = null,
    val actionError: String? = null
) {
    val filteredProducts: List<Product>
        get() {
            val query = search.trim()
            return if (query.isEmpty()) products else products.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.barcode.contains(query, ignoreCase = true)
            }
        }
}

// Recibe el repositorio (ya registrado en Koin) para no tener que tocar los modulos de di/.
class ProductManagementViewModel(
    private val listProducts: ListProductsUseCase,
    repository: ProductRepository
) : ViewModel() {
    private val updateProduct = UpdateProductUseCase(repository)
    private val deleteProduct = DeleteProductUseCase(repository)
    private val _state = MutableStateFlow(ProductManagementState())
    val state = _state.asStateFlow()

    fun setSearch(value: String) {
        _state.value = _state.value.copy(search = value)
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, pendingDeleteId = null)
            try {
                _state.value = _state.value.copy(products = listProducts(), isLoading = false)
            } catch (_: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "No se pudieron cargar los productos"
                )
            }
        }
    }

    fun emitEvent(event: ProductManagementEvent) {
        when (event) {
            is ProductManagementEvent.EditClicked -> _state.value = _state.value.copy(
                form = ProductFormState(event.product),
                pendingDeleteId = null,
                actionError = null
            )
            is ProductManagementEvent.BarcodeChanged -> editForm { copy(barcode = event.value) }
            is ProductManagementEvent.NameChanged -> editForm { copy(name = event.value) }
            is ProductManagementEvent.DescriptionChanged -> editForm { copy(description = event.value) }
            is ProductManagementEvent.PriceChanged -> editForm { copy(price = event.value) }
            is ProductManagementEvent.CostPriceChanged -> editForm { copy(costPrice = event.value) }
            is ProductManagementEvent.StockChanged -> editForm { copy(stock = event.value, stockEdited = true) }
            is ProductManagementEvent.MinStockChanged -> editForm { copy(minStock = event.value) }
            ProductManagementEvent.SaveClicked -> saveForm()
            ProductManagementEvent.FormDismissed -> _state.value = _state.value.copy(form = null)
            is ProductManagementEvent.DeleteClicked -> requestDelete(event.productId)
        }
    }

    private fun editForm(change: ProductFormState.() -> ProductFormState) {
        val form = _state.value.form ?: return
        if (form.isSaving) return
        _state.value = _state.value.copy(form = form.change().copy(error = null))
    }

    private fun saveForm() {
        val form = _state.value.form ?: return
        if (form.isSaving) return
        _state.value = _state.value.copy(form = form.copy(isSaving = true, error = null))

        viewModelScope.launch {
            val error = try {
                // Un texto que no es numero se convierte en un valor que el caso de uso rechaza.
                val product = form.original.copy(
                    barcode = form.barcode,
                    name = form.name,
                    description = form.description,
                    price = form.price.toAmount() ?: Double.NaN,
                    costPrice = if (form.costPrice.isBlank()) 0.0 else form.costPrice.toAmount() ?: Double.NaN,
                    stock = if (form.stock.isBlank()) 0L else form.stock.trim().toLongOrNull() ?: -1L,
                    minStock = form.minStock.trim().toLongOrNull() ?: -1L
                )
                when (val result = updateProduct(product, form.original.stock, form.stockEdited)) {
                    ProductUpdateResult.Updated -> null
                    is ProductUpdateResult.Invalid -> result.message
                }
            } catch (_: Exception) {
                "No se pudo guardar el producto"
            }

            if (error == null) {
                _state.value = _state.value.copy(form = null)
                refresh()
            } else {
                _state.value = _state.value.copy(form = form.copy(isSaving = false, error = error))
            }
        }
    }

    private fun String.toAmount(): Double? = parseBolivianAmount(this)

    // El primer toque pide confirmacion y el segundo elimina, como en el prototipo.
    private fun requestDelete(productId: String) {
        if (_state.value.pendingDeleteId != productId) {
            _state.value = _state.value.copy(pendingDeleteId = productId, actionError = null)
            return
        }
        _state.value = _state.value.copy(pendingDeleteId = null)
        viewModelScope.launch {
            try {
                deleteProduct(productId)
                refresh()
            } catch (_: Exception) {
                _state.value = _state.value.copy(actionError = "No se pudo eliminar el producto")
            }
        }
    }
}
