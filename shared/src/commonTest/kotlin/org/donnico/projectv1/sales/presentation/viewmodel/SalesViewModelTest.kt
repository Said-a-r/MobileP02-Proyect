package org.donnico.projectv1.sales.presentation.viewmodel

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.domain.repository.ProductRepository
import org.donnico.projectv1.product.domain.usecase.FindProductByBarcodeUseCase
import org.donnico.projectv1.product.domain.usecase.ListProductsUseCase
import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.domain.model.PaymentMethod
import org.donnico.projectv1.sales.domain.model.Sale
import org.donnico.projectv1.sales.domain.repository.SalesRepository
import org.donnico.projectv1.sales.domain.usecase.CalculateSaleTotalsUseCase
import org.donnico.projectv1.sales.domain.usecase.CheckoutSaleUseCase

class SalesViewModelTest {

    private val product = Product(
        id = "p1",
        barcode = "111",
        name = "Zapatilla",
        description = "Desc",
        price = 150.0,
        costPrice = 80.0,
        stock = 10,
        minStock = 2
    )

    private val fakeRepo = FakeProductRepository(listOf(product))
    private val listProductsUseCase = ListProductsUseCase(fakeRepo)
    private val findProductByBarcodeUseCase = FindProductByBarcodeUseCase(fakeRepo)
    private val calculateSaleTotalsUseCase = CalculateSaleTotalsUseCase()
    private val fakeSalesRepo = FakeSalesRepository()
    private val checkoutSaleUseCase = CheckoutSaleUseCase(fakeSalesRepo, calculateSaleTotalsUseCase)

    @Test
    fun `adding product and modifying cart items updates totals`() = runBlocking {
        val viewModel = SalesViewModel(
            listProductsUseCase = listProductsUseCase,
            findProductByBarcodeUseCase = findProductByBarcodeUseCase,
            calculateSaleTotalsUseCase = calculateSaleTotalsUseCase,
            checkoutSaleUseCase = checkoutSaleUseCase
        )

        kotlinx.coroutines.delay(50)

        viewModel.onEvent(SalesEvent.AddProductToCart(product))
        assertEquals(1, viewModel.state.value.cartItems.size)
        assertEquals(150.0, viewModel.state.value.total)

        viewModel.onEvent(SalesEvent.IncrementCartItem(product.id))
        assertEquals(2L, viewModel.state.value.cartItems.first().quantity)
        assertEquals(300.0, viewModel.state.value.total)

        viewModel.onEvent(SalesEvent.DecrementCartItem(product.id))
        assertEquals(1L, viewModel.state.value.cartItems.first().quantity)
        assertEquals(150.0, viewModel.state.value.total)

        viewModel.onEvent(SalesEvent.RemoveCartItem(product.id))
        assertTrue(viewModel.state.value.cartItems.isEmpty())
        assertEquals(0.0, viewModel.state.value.total)
    }

    @Test
    fun `checkout success updates state and clears cart`() = runBlocking {
        val viewModel = SalesViewModel(
            listProductsUseCase = listProductsUseCase,
            findProductByBarcodeUseCase = findProductByBarcodeUseCase,
            calculateSaleTotalsUseCase = calculateSaleTotalsUseCase,
            checkoutSaleUseCase = checkoutSaleUseCase
        )

        kotlinx.coroutines.delay(50)

        viewModel.onEvent(SalesEvent.AddProductToCart(product))
        viewModel.onEvent(SalesEvent.PaymentMethodChanged(PaymentMethod.CARD))
        assertEquals(150.0, viewModel.state.value.total)

        viewModel.onEvent(SalesEvent.CheckoutClicked)
        kotlinx.coroutines.delay(50)

        assertTrue(viewModel.state.value.saleSuccess)
        assertEquals(150.0, viewModel.state.value.lastCompletedTotal)
        assertEquals(PaymentMethod.CARD, viewModel.state.value.lastCompletedPaymentMethod)
        assertTrue(viewModel.state.value.cartItems.isEmpty())
    }

    private class FakeProductRepository(
        products: List<Product>
    ) : ProductRepository {
        private val mutableProducts = products.toMutableList()

        override suspend fun findByBarcode(barcode: String): Product? =
            mutableProducts.find { it.barcode == barcode }

        override suspend fun getAll(): List<Product> = mutableProducts

        override suspend fun save(product: Product) {
            val idx = mutableProducts.indexOfFirst { it.id == product.id }
            if (idx >= 0) mutableProducts[idx] = product else mutableProducts.add(product)
        }
    }

    private class FakeSalesRepository : SalesRepository {
        val sales = mutableListOf<Sale>()

        override suspend fun registerSale(sale: Sale, cartItems: List<CartItem>): Result<Unit> {
            sales.add(sale)
            return Result.success(Unit)
        }

        override suspend fun getSales(): List<Sale> = sales

        override fun observeSales(): Flow<List<Sale>> = MutableStateFlow(sales)
    }
}
