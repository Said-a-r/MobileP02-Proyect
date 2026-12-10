package org.donnico.projectv1.stock.presentation.viewmodel

import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.stock.domain.model.StockGender
import org.donnico.projectv1.stock.domain.model.StockMovement

data class StockState(
    val searchQuery: String = "",
    val availableProducts: List<Product> = emptyList(),
    val selectedProduct: Product? = null,
    val gender: StockGender = StockGender.WOMEN,
    val size: String = "",
    val quantityInput: String = "",
    val movements: List<StockMovement> = emptyList(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    /** Sugerencias de la búsqueda: solo aparecen si se escribe algo y no hay producto elegido. */
    val suggestions: List<Product>
        get() {
            val query = searchQuery.trim()
            if (query.isEmpty() || selectedProduct != null) return emptyList()
            return availableProducts
                .filter { it.name.contains(query, ignoreCase = true) || it.barcode.contains(query) }
                .take(MAX_SUGGESTIONS)
        }

    val showNoResults: Boolean
        get() = searchQuery.isNotBlank() && selectedProduct == null && suggestions.isEmpty()

    val quantity: Long? get() = quantityInput.toLongOrNull()

    /** Stock que tendrá el producto elegido si se confirma la entrada. */
    val resultingStock: Long?
        get() {
            val product = selectedProduct ?: return null
            val qty = quantity?.takeIf { it > 0 } ?: return null
            return product.stock + qty
        }

    val canSubmit: Boolean
        get() = !isSubmitting && selectedProduct != null && size.isNotEmpty() && (quantity ?: 0L) > 0L

    companion object {
        const val MAX_SUGGESTIONS = 6
    }
}
