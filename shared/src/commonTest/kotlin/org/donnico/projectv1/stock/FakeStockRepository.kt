package org.donnico.projectv1.stock

import kotlinx.coroutines.flow.MutableStateFlow
import org.donnico.projectv1.stock.domain.model.StockMovement
import org.donnico.projectv1.stock.domain.repository.StockRepository
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.domain.repository.ProductRepository

/** Repositorio de prueba que imita el contrato real: guardar movimiento + sumar stock a la vez. */
class FakeStockRepository(
    private val products: FakeProductRepository,
    private val failWith: Throwable? = null
) : StockRepository {
    private val movements = MutableStateFlow<List<StockMovement>>(emptyList())

    override suspend fun registerEntry(movement: StockMovement): Result<Long> {
        failWith?.let { return Result.failure(it) }
        val product = products.items.firstOrNull { it.barcode == movement.productBarcode }
            ?: return Result.failure(IllegalStateException("Producto no encontrado: ${movement.productName}"))
        val updated = product.copy(stock = product.stock + movement.quantity)
        products.items = products.items.map { if (it.id == product.id) updated else it }
        movements.value = listOf(movement) + movements.value
        return Result.success(updated.stock)
    }

    override suspend fun getMovements(): List<StockMovement> = movements.value

    override fun observeMovements() = movements
}

class FakeProductRepository(initial: List<Product>) : ProductRepository {
    var items: List<Product> = initial

    override suspend fun findByBarcode(barcode: String): Product? = items.firstOrNull { it.barcode == barcode }
    override suspend fun getAll(): List<Product> = items
    override suspend fun save(product: Product) {
        items = items.filter { it.id != product.id } + product
    }

    override suspend fun update(product: Product, expectedStock: Long, stockEdited: Boolean) = true

    override suspend fun delete(productId: String) = Unit

    override suspend fun increaseStock(productId: String, quantity: Long) = false

    override suspend fun decreaseStock(productId: String, quantity: Long) = false
}
