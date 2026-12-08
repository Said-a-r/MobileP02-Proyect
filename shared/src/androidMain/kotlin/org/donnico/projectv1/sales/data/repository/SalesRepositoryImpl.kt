package org.donnico.projectv1.sales.data.repository

import kotlinx.coroutines.flow.Flow
import org.donnico.projectv1.sales.data.datasource.SalesLocalDataSource
import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.domain.model.Sale
import org.donnico.projectv1.sales.domain.repository.SalesRepository

class SalesRepositoryImpl(
    private val localDataSource: SalesLocalDataSource
) : SalesRepository {
    override suspend fun registerSale(sale: Sale, cartItems: List<CartItem>): Result<Unit> {
        return localDataSource.registerSale(sale, cartItems)
    }

    override suspend fun getSales(): List<Sale> {
        return localDataSource.getSales()
    }

    override fun observeSales(): Flow<List<Sale>> {
        return localDataSource.observeSales()
    }
}
