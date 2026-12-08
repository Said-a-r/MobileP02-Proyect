package org.donnico.projectv1.sales.domain.repository

import kotlinx.coroutines.flow.Flow
import org.donnico.projectv1.sales.domain.model.Sale
import org.donnico.projectv1.sales.domain.model.CartItem

interface SalesRepository {
    suspend fun registerSale(sale: Sale, cartItems: List<CartItem>): Result<Unit>
    suspend fun getSales(): List<Sale>
    fun observeSales(): Flow<List<Sale>>
}
