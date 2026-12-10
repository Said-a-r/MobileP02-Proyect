package org.donnico.projectv1.stock.domain.usecase

import kotlinx.coroutines.runBlocking
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.stock.FakeProductRepository
import org.donnico.projectv1.stock.FakeStockRepository
import org.donnico.projectv1.stock.domain.model.StockGender
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RegisterStockEntryUseCaseTest {
    private val product = Product("p1", "111", "Zapatilla", "Desc", 150.0, 80.0, stock = 10, minStock = 2)
    private val products = FakeProductRepository(listOf(product))
    private val repository = FakeStockRepository(products)
    private val register = RegisterStockEntryUseCase(repository)

    private suspend fun entry(
        quantity: Long = 5,
        gender: StockGender = StockGender.WOMEN,
        size: String = "38",
        username: String = "maria"
    ) = register(
        movementId = "m1",
        product = product,
        quantity = quantity,
        gender = gender,
        size = size,
        username = username,
        userDisplayName = "Ana López",
        timestamp = 1000L
    )

    @Test
    fun `valid entry adds quantity to product stock and stores the movement`() = runBlocking<Unit> {
        val movement = entry(quantity = 5).getOrThrow()

        assertEquals(15L, products.items.single().stock)
        assertEquals(listOf(movement), repository.getMovements())
        assertEquals("p1", movement.productId)
        assertEquals("111", movement.productBarcode)
        assertEquals(StockGender.WOMEN, movement.gender)
        assertEquals("38", movement.size)
        assertEquals("maria", movement.username)
        assertEquals("Ana López", movement.userDisplayName)
        assertEquals(1000L, movement.timestamp)
    }

    @Test
    fun `zero or negative quantity is rejected and nothing changes`() = runBlocking<Unit> {
        assertTrue(entry(quantity = 0).isFailure)
        assertTrue(entry(quantity = -3).isFailure)

        assertEquals(10L, products.items.single().stock)
        assertTrue(repository.getMovements().isEmpty())
    }

    @Test
    fun `quantity above the limit is rejected`() = runBlocking<Unit> {
        val result = entry(quantity = RegisterStockEntryUseCase.MAX_ENTRY_QUANTITY + 1)

        assertTrue(result.isFailure)
        assertEquals(10L, products.items.single().stock)
    }

    @Test
    fun `size must belong to the selected section`() = runBlocking<Unit> {
        // 35 existe en Dama pero no en Caballero; 46 al revés.
        assertTrue(entry(gender = StockGender.MEN, size = "35").isFailure)
        assertTrue(entry(gender = StockGender.WOMEN, size = "46").isFailure)
        assertTrue(entry(size = "").isFailure)
        assertTrue(entry(gender = StockGender.MEN, size = "46").isSuccess)
    }

    @Test
    fun `blank user is rejected`() = runBlocking<Unit> {
        assertTrue(entry(username = "  ").isFailure)
        assertEquals(10L, products.items.single().stock)
    }

    @Test
    fun `repository failure is propagated and stock is untouched`() = runBlocking<Unit> {
        val failing = RegisterStockEntryUseCase(FakeStockRepository(products, failWith = IllegalStateException("boom")))

        val result = failing("m2", product, 4, StockGender.MEN, "42", "maria", "Ana", 5L)

        assertEquals("boom", result.exceptionOrNull()?.message)
        assertEquals(10L, products.items.single().stock)
    }
}
