package org.donnico.projectv1.sales.domain.usecase

import kotlin.test.Test
import kotlin.test.assertEquals
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.domain.model.DiscountType

class CalculateSaleTotalsUseCaseTest {
    private val useCase = CalculateSaleTotalsUseCase()

    private val product1 = Product(
        id = "p1",
        barcode = "111",
        name = "Zapatilla",
        description = "Desc",
        price = 200.0,
        costPrice = 100.0,
        stock = 10,
        minStock = 2
    )

    private val product2 = Product(
        id = "p2",
        barcode = "222",
        name = "Sandalia",
        description = "Desc",
        price = 120.0,
        costPrice = 60.0,
        stock = 10,
        minStock = 2
    )

    @Test
    fun `calculates subtotal correctly without discount`() {
        val cartItems = listOf(
            CartItem(product = product1, quantity = 1L), // 200.0
            CartItem(product = product2, quantity = 1L)  // 120.0
        )
        val calculation = useCase(cartItems, DiscountType.None)

        assertEquals(320.0, calculation.subtotal)
        assertEquals(0.0, calculation.discountAmount)
        assertEquals(320.0, calculation.total)
    }

    @Test
    fun `calculates percentage discount correctly`() {
        val cartItems = listOf(
            CartItem(product = product1, quantity = 1L), // 200.0
            CartItem(product = product2, quantity = 1L)  // 120.0 -> Subtotal = 320.0
        )
        val calculation = useCase(cartItems, DiscountType.Percentage(10.0))

        assertEquals(320.0, calculation.subtotal)
        assertEquals(32.0, calculation.discountAmount)
        assertEquals(288.0, calculation.total)
    }

    @Test
    fun `calculates fixed discount and caps it at subtotal`() {
        val cartItems = listOf(CartItem(product = product1, quantity = 1L))

        val fixedDiscount = useCase(cartItems, DiscountType.Fixed(50.0))
        assertEquals(50.0, fixedDiscount.discountAmount)
        assertEquals(150.0, fixedDiscount.total)

        val excessiveDiscount = useCase(cartItems, DiscountType.Fixed(250.0))
        assertEquals(200.0, excessiveDiscount.discountAmount)
        assertEquals(0.0, excessiveDiscount.total)
    }

    @Test
    fun `percentage discount respects 0 to 100 range coercion`() {
        val cartItems = listOf(
            CartItem(product = product1, quantity = 1L) // 200.0
        )
        val calculation = useCase(cartItems, DiscountType.Percentage(150.0))

        assertEquals(200.0, calculation.subtotal)
        assertEquals(200.0, calculation.discountAmount) // coerced to 100%
        assertEquals(0.0, calculation.total)
    }

    @Test
    fun `returns zero totals for empty cart`() {
        val calculation = useCase(emptyList(), DiscountType.Percentage(10.0))

        assertEquals(0.0, calculation.subtotal)
        assertEquals(0.0, calculation.discountAmount)
        assertEquals(0.0, calculation.total)
    }
}
