package org.donnico.projectv1.product.domain.usecase

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.domain.model.ProductUpdateResult
import org.donnico.projectv1.product.domain.repository.ProductRepository

class UpdateAndDeleteProductUseCaseTest {
    private val shoe = Product("1", "7790000000010", "Zapatilla urbana", "", 350.0, 190.0, 12, 3)
    private val sandal = Product("2", "7790000000027", "Sandalia dama", "", 220.0, 115.0, 8, 3)
    private val repository = FakeRepository(mutableListOf(shoe, sandal))
    private val update = UpdateProductUseCase(repository)

    @Test
    fun `updates product keeping its id`() = runBlocking {
        val result = update(shoe.copy(barcode = " 779 0000000041 ", name = " Zapatilla nueva "), shoe.stock, false)

        assertEquals(ProductUpdateResult.Updated, result)
        assertEquals(shoe.copy(barcode = "7790000000041", name = "Zapatilla nueva"), repository.products[0])
    }

    @Test
    fun `rejects barcode of another product`() = runBlocking {
        val result = update(shoe.copy(barcode = sandal.barcode), shoe.stock, false)

        assertIs<ProductUpdateResult.Invalid>(result)
        assertEquals(listOf(shoe, sandal), repository.products)
    }

    @Test
    fun `rejects invalid values`() = runBlocking {
        val invalid = listOf(
            shoe.copy(barcode = " "),
            shoe.copy(name = " "),
            shoe.copy(price = 0.0),
            shoe.copy(price = Double.NaN),
            shoe.copy(costPrice = -1.0),
            shoe.copy(stock = -1),
            shoe.copy(minStock = -1)
        )

        invalid.forEach { assertIs<ProductUpdateResult.Invalid>(update(it, shoe.stock, false)) }
        assertEquals(listOf(shoe, sandal), repository.products)
    }

    @Test
    fun `deletes only the chosen product`() = runBlocking {
        DeleteProductUseCase(repository)(shoe.id)

        assertEquals(listOf(sandal), repository.products)
    }

    private class FakeRepository(val products: MutableList<Product>) : ProductRepository {
        override suspend fun findByBarcode(barcode: String) = products.firstOrNull { it.barcode == barcode }

        override suspend fun getAll(): List<Product> = products.toList()

        override suspend fun save(product: Product) {
            products.add(product)
        }

        override suspend fun update(product: Product, expectedStock: Long, stockEdited: Boolean): Boolean {
            products[products.indexOfFirst { it.id == product.id }] = product
            return true
        }

        override suspend fun delete(productId: String) {
            products.removeAll { it.id == productId }
        }

        override suspend fun increaseStock(productId: String, quantity: Long) = false

        override suspend fun decreaseStock(productId: String, quantity: Long) = false
    }
}
