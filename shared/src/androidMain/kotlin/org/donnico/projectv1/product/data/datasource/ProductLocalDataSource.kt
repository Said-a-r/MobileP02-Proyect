package org.donnico.projectv1.product.data.datasource

import org.donnico.projectv1.product.data.local.ProductDao
import org.donnico.projectv1.product.data.mapper.toDomain
import org.donnico.projectv1.product.data.mapper.toEntity
import org.donnico.projectv1.product.domain.model.Product

class ProductLocalDataSource(
    private val productDao: ProductDao
) {
    suspend fun findByBarcode(barcode: String): Product? =
        productDao.findByBarcode(barcode)?.toDomain()

    suspend fun getAll(): List<Product> = productDao.getAll().map { it.toDomain() }

    suspend fun save(product: Product) {
        productDao.insertOrReplace(product.toEntity())
    }

    suspend fun update(product: Product, expectedStock: Long, stockEdited: Boolean): Boolean =
        productDao.update(
            product.id,
            product.barcode,
            product.name,
            product.description,
            product.price,
            product.costPrice,
            product.minStock,
            product.stock,
            expectedStock,
            stockEdited
        ) == 1

    suspend fun delete(productId: String) {
        productDao.deleteById(productId)
    }

    suspend fun adjustStock(productId: String, delta: Long): Boolean =
        productDao.adjustStock(productId, delta) == 1

}
