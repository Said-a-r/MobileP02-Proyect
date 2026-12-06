package org.donnico.projectv1.product.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.domain.usecase.ListProductsUseCase

data class ProductManagementState(
    val products: List<Product> = emptyList(),
    val search: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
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

class ProductManagementViewModel(
    private val listProducts: ListProductsUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ProductManagementState())
    val state = _state.asStateFlow()

    fun setSearch(value: String) {
        _state.value = _state.value.copy(search = value)
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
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
}
