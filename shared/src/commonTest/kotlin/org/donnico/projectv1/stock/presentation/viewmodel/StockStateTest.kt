package org.donnico.projectv1.stock.presentation.viewmodel

import org.donnico.projectv1.product.domain.model.Product
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StockStateTest {
    private val nike = Product("p1", "111", "Zapatilla Nike", "", 100.0, 50.0, 10, 2)
    private val bota = Product("p2", "222", "Bota caballero", "", 100.0, 50.0, 3, 2)
    private val base = StockState(availableProducts = listOf(nike, bota))

    @Test
    fun `no suggestions for blank query`() {
        assertTrue(base.copy(searchQuery = "  ").suggestions.isEmpty())
        assertFalse(base.copy(searchQuery = "  ").showNoResults)
    }

    @Test
    fun `suggestions match name ignoring case and barcode`() {
        assertEquals(listOf(nike), base.copy(searchQuery = "nike").suggestions)
        assertEquals(listOf(bota), base.copy(searchQuery = "222").suggestions)
    }

    @Test
    fun `no results flag appears when nothing matches`() {
        val state = base.copy(searchQuery = "sandalia")
        assertTrue(state.suggestions.isEmpty())
        assertTrue(state.showNoResults)
    }

    @Test
    fun `suggestions are hidden once a product is selected`() {
        assertTrue(base.copy(searchQuery = "Zapatilla Nike", selectedProduct = nike).suggestions.isEmpty())
    }

    @Test
    fun `resulting stock needs product and positive quantity`() {
        assertNull(base.copy(quantityInput = "5").resultingStock)
        assertNull(base.copy(selectedProduct = nike, quantityInput = "0").resultingStock)
        assertEquals(15L, base.copy(selectedProduct = nike, quantityInput = "5").resultingStock)
    }

    @Test
    fun `can submit only with product size and positive quantity and not submitting`() {
        val ready = base.copy(selectedProduct = nike, size = "38", quantityInput = "2")
        assertTrue(ready.canSubmit)
        assertFalse(ready.copy(selectedProduct = null).canSubmit)
        assertFalse(ready.copy(size = "").canSubmit)
        assertFalse(ready.copy(quantityInput = "").canSubmit)
        assertFalse(ready.copy(quantityInput = "0").canSubmit)
        assertFalse(ready.copy(isSubmitting = true).canSubmit)
    }
}
