package org.donnico.projectv1.sales.presentation.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import org.donnico.projectv1.core.format.parseBolivianAmount
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.domain.usecase.FindProductByBarcodeUseCase
import org.donnico.projectv1.product.domain.usecase.ListProductsUseCase
import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.domain.model.DiscountType
import org.donnico.projectv1.sales.domain.usecase.CalculateSaleTotalsUseCase
import org.donnico.projectv1.sales.domain.usecase.CheckoutSaleUseCase
import org.donnico.projectv1.auth.domain.usecase.ObserveSessionUseCase
class SalesViewModel(
    private val listProductsUseCase: ListProductsUseCase,
    private val findProductByBarcodeUseCase: FindProductByBarcodeUseCase,
    private val calculateSaleTotalsUseCase: CalculateSaleTotalsUseCase,
    private val checkoutSaleUseCase: CheckoutSaleUseCase,
    private val observeSessionUseCase: ObserveSessionUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SalesState())
    val state = _state.asStateFlow()

    init {
        loadProducts()
    }

    fun onEvent(event: SalesEvent) {
        if (_state.value.isSubmitting) return
        if (_state.value.saleSuccess && event !is SalesEvent.DismissMessageClicked) {
            _state.value = _state.value.copy(
                saleSuccess = false,
                lastCompletedTotal = null
            )
        }
        when (event) {
            is SalesEvent.SearchQueryChanged -> updateSearchQuery(event.query)
            is SalesEvent.AddProductToCart -> addProductToCart(event.product)
            is SalesEvent.IncrementCartItem -> incrementCartItem(event.productId)
            is SalesEvent.DecrementCartItem -> decrementCartItem(event.productId)
            is SalesEvent.RemoveCartItem -> removeCartItem(event.productId)
            is SalesEvent.DiscountTypeSelected -> updateDiscountType(event.isPercentage)
            is SalesEvent.DiscountInputChanged -> updateDiscountInput(event.value)
            SalesEvent.CheckoutClicked -> checkout()
            SalesEvent.CancelSaleClicked -> cancelSale()
            SalesEvent.DismissMessageClicked -> dismissMessage()
        }
    }

    private fun loadProducts() {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                val products = listProductsUseCase()
                val currentQuery = _state.value.searchQuery
                _state.value = _state.value.copy(
                    availableProducts = products,
                    filteredProducts = filterProducts(products, currentQuery)
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(errorMessage = "Error al cargar productos: ${e.message}")
            }
        }
    }

    private fun updateSearchQuery(query: String) {
        val currentState = _state.value
        val filtered = filterProducts(currentState.availableProducts, query)
        _state.value = currentState.copy(
            searchQuery = query,
            filteredProducts = filtered
        )
    }

    private fun filterProducts(products: List<Product>, query: String): List<Product> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return products
        return products.filter {
            it.name.contains(trimmed, ignoreCase = true) ||
            it.barcode.contains(trimmed, ignoreCase = true)
        }
    }

    private fun addProductToCart(product: Product) {
        val currentState = _state.value
        val existingItem = currentState.cartItems.find { it.product.id == product.id }
        val currentQuantityInCart = existingItem?.quantity ?: 0L

        if (currentQuantityInCart + 1 > product.stock) {
            _state.value = currentState.copy(
                errorMessage = "Stock insuficiente para ${product.name} (Disponible: ${product.stock})"
            )
            return
        }

        val updatedCart = if (existingItem != null) {
            currentState.cartItems.map {
                if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it
            }
        } else {
            currentState.cartItems + CartItem(product = product, quantity = 1L)
        }

        updateCartAndTotals(updatedCart)
    }

    private fun incrementCartItem(productId: String) {
        val currentState = _state.value
        val cartItem = currentState.cartItems.find { it.product.id == productId } ?: return
        val product = cartItem.product

        if (cartItem.quantity + 1 > product.stock) {
            _state.value = currentState.copy(
                errorMessage = "Stock insuficiente para ${product.name} (Disponible: ${product.stock})"
            )
            return
        }

        val updatedCart = currentState.cartItems.map {
            if (it.product.id == productId) it.copy(quantity = it.quantity + 1) else it
        }
        updateCartAndTotals(updatedCart)
    }

    private fun decrementCartItem(productId: String) {
        val currentState = _state.value
        val updatedCart = currentState.cartItems.mapNotNull {
            if (it.product.id == productId) {
                if (it.quantity > 1) it.copy(quantity = it.quantity - 1) else null
            } else {
                it
            }
        }
        updateCartAndTotals(updatedCart)
    }

    private fun removeCartItem(productId: String) {
        val currentState = _state.value
        val updatedCart = currentState.cartItems.filter { it.product.id != productId }
        updateCartAndTotals(updatedCart)
    }

    private fun updateDiscountInput(value: String) {
        val currentState = _state.value
        val cleanValue = value.filter { it.isDigit() || it == '.' || it == ',' }
        val newDiscountType = discountTypeFor(cleanValue, currentState.discountIsPercentage)
        val calculation = calculateSaleTotalsUseCase(currentState.cartItems, newDiscountType)
        _state.value = currentState.copy(
            discountInput = cleanValue,
            discountType = newDiscountType,
            subtotal = calculation.subtotal,
            discountAmount = calculation.discountAmount,
            total = calculation.total
        )
    }

    private fun updateDiscountType(isPercentage: Boolean) {
        val currentState = _state.value
        val discountType = discountTypeFor(currentState.discountInput, isPercentage)
        val calculation = calculateSaleTotalsUseCase(currentState.cartItems, discountType)
        _state.value = currentState.copy(
            discountIsPercentage = isPercentage,
            discountType = discountType,
            discountAmount = calculation.discountAmount,
            total = calculation.total
        )
    }

    private fun discountTypeFor(input: String, isPercentage: Boolean): DiscountType {
        val amount = parseBolivianAmount(input) ?: 0.0
        if (amount <= 0.0) return DiscountType.None
        return if (isPercentage) {
            DiscountType.Percentage(amount.coerceAtMost(100.0))
        } else {
            DiscountType.Fixed(amount)
        }
    }

    private fun updateCartAndTotals(cartItems: List<CartItem>) {
        val currentState = _state.value
        val calculation = calculateSaleTotalsUseCase(cartItems, currentState.discountType)
        _state.value = currentState.copy(
            cartItems = cartItems,
            subtotal = calculation.subtotal,
            discountAmount = calculation.discountAmount,
            total = calculation.total
        )
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun checkout() {
        val currentState = _state.value
        if (currentState.isSubmitting) return
        if (currentState.cartItems.isEmpty()) {
            _state.value = currentState.copy(errorMessage = "El carrito está vacío")
            return
        }

        _state.value = currentState.copy(isSubmitting = true, errorMessage = null)

        viewModelScope.launch(Dispatchers.Default) {
            val saleId = "SALE-${Uuid.random()}"
            val timestamp = kotlin.time.Clock.System.now().toEpochMilliseconds()

            val completedTotal = currentState.total
            val currentQuery = currentState.searchQuery
            val activeSeller = observeSessionUseCase().value?.username.orEmpty()
            val result = checkoutSaleUseCase(
                saleId = saleId,
                sellerUsername = activeSeller,
                cartItems = currentState.cartItems,
                discountType = currentState.discountType,
                timestamp = timestamp
            )

            result.fold(
                onSuccess = {
                    _state.value = SalesState(
                        saleSuccess = true,
                        lastCompletedTotal = completedTotal,
                        searchQuery = currentQuery,
                        availableProducts = _state.value.availableProducts,
                        filteredProducts = _state.value.filteredProducts
                    )
                    loadProducts()
                },
                onFailure = { e ->
                    _state.value = currentState.copy(
                        isSubmitting = false,
                        errorMessage = e.message ?: "Error al registrar la venta"
                    )
                }
            )
        }
    }

    private fun cancelSale() {
        _state.value = SalesState(
            availableProducts = _state.value.availableProducts,
            filteredProducts = _state.value.filteredProducts
        )
    }

    private fun dismissMessage() {
        _state.value = _state.value.copy(
            errorMessage = null,
            saleSuccess = false,
            lastCompletedTotal = null
        )
    }
}
