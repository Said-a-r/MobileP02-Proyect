package org.donnico.projectv1.stock.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.donnico.projectv1.auth.domain.usecase.ObserveSessionUseCase
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.domain.usecase.ListProductsUseCase
import org.donnico.projectv1.stock.domain.model.StockGender
import org.donnico.projectv1.stock.domain.usecase.ObserveStockMovementsUseCase
import org.donnico.projectv1.stock.domain.usecase.RegisterStockEntryUseCase

class StockViewModel(
    private val listProductsUseCase: ListProductsUseCase,
    private val registerStockEntryUseCase: RegisterStockEntryUseCase,
    private val observeStockMovementsUseCase: ObserveStockMovementsUseCase,
    private val observeSessionUseCase: ObserveSessionUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(StockState())
    val state = _state.asStateFlow()

    init {
        observeMovements()
        loadProducts()
    }

    fun emitEvent(event: StockEvent) {
        when (event) {
            StockEvent.ScreenShown -> loadProducts()
            is StockEvent.SearchQueryChanged -> _state.update {
                // Escribir de nuevo invalida el producto elegido (igual que StockEntry.tsx).
                it.copy(searchQuery = event.query, selectedProduct = null, errorMessage = null)
            }
            is StockEvent.ProductSelected -> _state.update {
                it.copy(
                    selectedProduct = event.product,
                    searchQuery = event.product.name,
                    errorMessage = null,
                    successMessage = null
                )
            }
            StockEvent.ProductCleared -> _state.update {
                it.copy(selectedProduct = null, searchQuery = "")
            }
            is StockEvent.GenderSelected -> _state.update {
                // Cada sección tiene sus tallas: al cambiar de sección se limpia la talla.
                if (it.gender == event.gender) it else it.copy(gender = event.gender, size = "")
            }
            is StockEvent.SizeSelected -> _state.update {
                if (it.gender.isValidSize(event.size)) it.copy(size = event.size) else it
            }
            is StockEvent.QuantityChanged -> _state.update {
                it.copy(quantityInput = event.value.filter(Char::isDigit).take(MAX_QUANTITY_DIGITS))
            }
            StockEvent.QuantityIncremented -> _state.update {
                it.copy(quantityInput = ((it.quantity ?: 0L) + 1).coerceAtMost(MAX_QUANTITY).toString())
            }
            StockEvent.QuantityDecremented -> _state.update {
                it.copy(quantityInput = ((it.quantity ?: 1L) - 1).coerceAtLeast(1L).toString())
            }
            StockEvent.SubmitClicked -> submit()
            StockEvent.DismissMessageClicked -> _state.update {
                it.copy(errorMessage = null, successMessage = null)
            }
        }
    }

    private fun observeMovements() {
        viewModelScope.launch(Dispatchers.Default) {
            observeStockMovementsUseCase()
                .catch { e ->
                    _state.update { it.copy(errorMessage = "Error al cargar movimientos: ${e.message}") }
                }
                .collect { movements -> _state.update { it.copy(movements = movements) } }
        }
    }

    private fun loadProducts() {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                val products = listProductsUseCase()
                _state.update { current ->
                    // Si había un producto elegido se actualiza con su stock real.
                    val refreshedSelection = current.selectedProduct?.let { selected ->
                        products.firstOrNull { it.id == selected.id } ?: selected
                    }
                    current.copy(availableProducts = products, selectedProduct = refreshedSelection)
                }
            } catch (e: Exception) {
                _state.update { it.copy(errorMessage = "Error al cargar productos: ${e.message}") }
            }
        }
    }

    private fun submit() {
        val current = _state.value
        if (current.isSubmitting) return

        val product = current.selectedProduct
        if (product == null) {
            fail("Selecciona un modelo de calzado")
            return
        }
        if (current.size.isEmpty()) {
            fail("Selecciona una talla")
            return
        }
        val quantity = current.quantity
        if (quantity == null || quantity <= 0L) {
            fail("La cantidad debe ser mayor a cero")
            return
        }
        val user = observeSessionUseCase().value
        if (user == null) {
            fail("No hay una sesión activa")
            return
        }

        _state.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }

        viewModelScope.launch(Dispatchers.Default) {
            val timestamp = kotlin.time.Clock.System.now().toEpochMilliseconds()
            val result = registerStockEntryUseCase(
                movementId = "STOCK-$timestamp",
                product = product,
                quantity = quantity,
                gender = current.gender,
                size = current.size,
                username = user.username,
                userDisplayName = user.name,
                timestamp = timestamp
            )

            result.fold(
                onSuccess = { movement ->
                    _state.update {
                        it.copy(
                            isSubmitting = false,
                            searchQuery = "",
                            selectedProduct = null,
                            size = "",
                            quantityInput = "",
                            successMessage = successText(movement.quantity, movement.size, movement.gender, movement.productName)
                        )
                    }
                    loadProducts()
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = e.message ?: "No se pudo registrar la entrada"
                        )
                    }
                }
            )
        }
    }

    private fun fail(message: String) {
        _state.update { it.copy(errorMessage = message, successMessage = null) }
    }

    private fun successText(quantity: Long, size: String, gender: StockGender, productName: String): String {
        val pares = if (quantity == 1L) "par" else "pares"
        return "Se registraron $quantity $pares de la talla $size (${gender.label}) de \"$productName\""
    }

    private companion object {
        const val MAX_QUANTITY_DIGITS = 5
        const val MAX_QUANTITY = RegisterStockEntryUseCase.MAX_ENTRY_QUANTITY
    }
}
