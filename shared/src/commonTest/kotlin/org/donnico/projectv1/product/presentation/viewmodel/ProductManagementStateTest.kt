package org.donnico.projectv1.product.presentation.viewmodel

import kotlin.test.Test
import kotlin.test.assertEquals
import org.donnico.projectv1.product.domain.model.Product

class ProductManagementStateTest {
    private val products = listOf(
        Product("1", "7790000000010", "Zapatilla urbana", "", 350.0, 0.0, 12, 3),
        Product("2", "7790000000027", "Sandalia dama", "", 220.0, 0.0, 8, 3)
    )

    @Test
    fun findsProductByBarcodeFromScanner() {
        val state = ProductManagementState(products = products, search = "7790000000027")

        assertEquals(listOf(products[1]), state.filteredProducts)
    }

    @Test
    fun findsProductByNameIgnoringCase() {
        val state = ProductManagementState(products = products, search = " ZAPATILLA ")

        assertEquals(listOf(products[0]), state.filteredProducts)
    }
}
