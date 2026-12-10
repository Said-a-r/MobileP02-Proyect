package org.donnico.projectv1.stock.data.datasource

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.donnico.projectv1.product.data.local.ProductDao
import org.donnico.projectv1.product.domain.repository.ProductRepository
import org.donnico.projectv1.stock.data.local.StockMovementDao
import org.donnico.projectv1.stock.data.mapper.toDomain
import org.donnico.projectv1.stock.data.mapper.toEntity
import org.donnico.projectv1.stock.domain.model.StockMovement

class StockLocalDataSource(
    private val stockMovementDao: StockMovementDao,
    private val productDao: ProductDao,
    private val database: DonNicoRoomDatabase,
    private val productRepository: ProductRepository
) {
    suspend fun getMovements(): List<StockMovement> =
        stockMovementDao.getAll().map { it.toDomain() }

    fun observeMovements(): Flow<List<StockMovement>> =
        stockMovementDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun registerEntry(movement: StockMovement): Result<Long> {
        return try {
            val newStock = database.withTransaction {
                // Se lee el stock real de Room: el que ve la pantalla puede estar desactualizado.
                val product = productDao.findById(movement.productId)
                    ?: throw IllegalStateException("Producto no encontrado: ${movement.productName}")

                if (!productRepository.increaseStock(product.id, movement.quantity)) {
                    throw IllegalStateException("No se pudo aumentar el stock de ${product.name}")
                }
                val updatedStock = product.stock + movement.quantity
                stockMovementDao.insert(
                    movement.copy(
                        productId = product.id,
                        productBarcode = product.barcode,
                        productName = product.name
                    ).toEntity()
                )
                updatedStock
            }
            Result.success(newStock)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
