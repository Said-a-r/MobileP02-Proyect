package org.donnico.projectv1.sales.data.datasource

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.donnico.projectv1.product.data.local.ProductDao
import org.donnico.projectv1.product.domain.repository.ProductRepository
import org.donnico.projectv1.sales.data.local.SaleDao
import org.donnico.projectv1.sales.data.mapper.toDomain
import org.donnico.projectv1.sales.data.mapper.toEntity
import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.domain.model.Sale

class SalesLocalDataSource(
    private val saleDao: SaleDao,
    private val productDao: ProductDao,
    private val database: DonNicoRoomDatabase,
    private val productRepository: ProductRepository
) {
    suspend fun getSales(): List<Sale> {
        return saleDao.getAll().map { it.toDomain() }
    }

    fun observeSales(): Flow<List<Sale>> {
        return saleDao.observeAll().map { list -> list.map { it.toDomain() } }
    }

    suspend fun registerSale(sale: Sale, cartItems: List<CartItem>): Result<Unit> {
        return try {
            database.withTransaction {
                for (cartItem in cartItems) {
                    val productEntity = productDao.findById(cartItem.product.id)
                        ?: throw IllegalStateException("Producto no encontrado: ${cartItem.product.name}")

                    if (productEntity.stock < cartItem.quantity) {
                        throw IllegalStateException("Stock insuficiente para ${productEntity.name} (Disponible: ${productEntity.stock}, Requerido: ${cartItem.quantity})")
                    }

                    if (!productRepository.decreaseStock(productEntity.id, cartItem.quantity)) {
                        throw IllegalStateException("Stock insuficiente para ${productEntity.name}")
                    }
                }

                saleDao.insertSale(sale.toEntity())
                val saleItemEntities = sale.items.map { it.toEntity(sale.id) }
                saleDao.insertSaleItems(saleItemEntities)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
