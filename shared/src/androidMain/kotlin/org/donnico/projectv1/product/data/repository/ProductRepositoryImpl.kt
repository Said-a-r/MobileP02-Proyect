package org.donnico.projectv1.product.data.repository

import org.donnico.projectv1.product.data.datasource.ProductLocalDataSource
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.domain.repository.ProductRepository

class ProductRepositoryImpl(
    private val localDataSource: ProductLocalDataSource
) : ProductRepository {
    override suspend fun findByBarcode(barcode: String): Product? =
        localDataSource.findByBarcode(barcode)

    override suspend fun getAll(): List<Product> = localDataSource.getAll()

    override suspend fun save(product: Product) {
        localDataSource.save(product)
    }

    override suspend fun update(product: Product, expectedStock: Long, stockEdited: Boolean): Boolean =
        localDataSource.update(product, expectedStock, stockEdited)

    override suspend fun delete(productId: String) {
        localDataSource.delete(productId)
    }

    override suspend fun increaseStock(productId: String, quantity: Long): Boolean {
        require(quantity > 0) { "La cantidad debe ser mayor que cero" }
        return localDataSource.adjustStock(productId, quantity)
    }

    override suspend fun decreaseStock(productId: String, quantity: Long): Boolean {
        require(quantity > 0) { "La cantidad debe ser mayor que cero" }
        return localDataSource.adjustStock(productId, -quantity)
    }
}
