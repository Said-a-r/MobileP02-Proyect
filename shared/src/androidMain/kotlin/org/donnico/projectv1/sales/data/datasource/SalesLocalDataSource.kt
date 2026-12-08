package org.donnico.projectv1.sales.data.datasource

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.donnico.projectv1.product.data.local.ProductDao
import org.donnico.projectv1.sales.data.local.SaleDao
import org.donnico.projectv1.sales.data.mapper.toDomain
import org.donnico.projectv1.sales.data.mapper.toEntity
import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.domain.model.Sale

class SalesLocalDataSource(
    private val saleDao: SaleDao,
    private val productDao: ProductDao,
    private val database: DonNicoRoomDatabase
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
                // 1. Validate stock and update product stock atomically
                for (cartItem in cartItems) {
                    val productEntity = productDao.findByBarcode(cartItem.product.barcode)
                        ?: throw IllegalStateException("Producto no encontrado: ${cartItem.product.name}")

                    if (productEntity.stock < cartItem.quantity) {
                        throw IllegalStateException("Stock insuficiente para ${productEntity.name} (Disponible: ${productEntity.stock}, Requerido: ${cartItem.quantity})")
                    }

                    val updatedStock = productEntity.stock - cartItem.quantity
                    productDao.insertOrReplace(productEntity.copy(stock = updatedStock))
                }

                // 2. Insert Sale and Sale Items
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
