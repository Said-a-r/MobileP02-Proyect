package org.donnico.projectv1.product.domain.repository

import org.donnico.projectv1.product.domain.model.Product

interface ProductRepository {
    suspend fun findByBarcode(barcode: String): Product?

    suspend fun getAll(): List<Product>

    suspend fun save(product: Product)

    suspend fun update(product: Product, expectedStock: Long, stockEdited: Boolean): Boolean

    suspend fun delete(productId: String)

    /** Suma stock. Devuelve false si el producto no existe. */
    suspend fun increaseStock(productId: String, quantity: Long): Boolean

    /** Resta stock. Devuelve false, sin cambiar nada, si el producto no existe o no alcanza. */
    suspend fun decreaseStock(productId: String, quantity: Long): Boolean
}
