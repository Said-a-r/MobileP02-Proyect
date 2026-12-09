package org.donnico.projectv1.sales.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.domain.model.DiscountType
import org.donnico.projectv1.sales.domain.model.PaymentMethod
import org.donnico.projectv1.sales.domain.model.Sale
import org.donnico.projectv1.sales.domain.repository.SalesRepository

class CheckoutSaleUseCaseTest {

    private val product = Product(
        id = "p1",
        barcode = "111",
        name = "Zapatilla",
        description = "Desc",
        price = 100.0,
        costPrice = 50.0,
        stock = 5,
        minStock = 2
    )

    @Test
    fun `successful checkout registers sale with correct totals and items`() = runBlocking {
        val fakeRepo = FakeSalesRepository()
        val checkoutUseCase = CheckoutSaleUseCase(salesRepository = fakeRepo)

        val cartItems = listOf(CartItem(product = product, quantity = 2L))
        val result = checkoutUseCase(
            saleId = "sale-1",
            sellerUsername = "admin",
            cartItems = cartItems,
            discountType = DiscountType.None,
            paymentMethod = PaymentMethod.CASH,
            timestamp = 123456789L
        )

        assertTrue(result.isSuccess)
        val sale = result.getOrThrow()
        assertEquals("sale-1", sale.id)
        assertEquals("admin", sale.sellerUsername)
        assertEquals(200.0, sale.total)
        assertEquals(PaymentMethod.CASH, sale.paymentMethod)
        assertEquals(1, fakeRepo.registeredSales.size)
    }

    @Test
    fun `fails checkout when cart is empty`() = runBlocking {
        val fakeRepo = FakeSalesRepository()
        val checkoutUseCase = CheckoutSaleUseCase(salesRepository = fakeRepo)

        val result = checkoutUseCase(
            saleId = "sale-2",
            sellerUsername = "admin",
            cartItems = emptyList(),
            discountType = DiscountType.None,
            paymentMethod = PaymentMethod.CARD,
            timestamp = 123456789L
        )

        assertTrue(result.isFailure)
    }

    @Test
    fun `fails checkout when quantity exceeds stock`() = runBlocking {
        val fakeRepo = FakeSalesRepository()
        val checkoutUseCase = CheckoutSaleUseCase(salesRepository = fakeRepo)

        val cartItems = listOf(CartItem(product = product, quantity = 10L)) // Stock is 5
        val result = checkoutUseCase(
            saleId = "sale-3",
            sellerUsername = "admin",
            cartItems = cartItems,
            discountType = DiscountType.None,
            paymentMethod = PaymentMethod.TRANSFER,
            timestamp = 123456789L
        )

        assertTrue(result.isFailure)
    }

    private class FakeSalesRepository : SalesRepository {
        val registeredSales = mutableListOf<Sale>()

        override suspend fun registerSale(sale: Sale, cartItems: List<CartItem>): Result<Unit> {
            registeredSales.add(sale)
            return Result.success(Unit)
        }

        override suspend fun getSales(): List<Sale> = registeredSales

        override fun observeSales(): Flow<List<Sale>> = MutableStateFlow(registeredSales)
    }
}
