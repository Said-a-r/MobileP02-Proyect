package org.donnico.projectv1.stock.data.repository

import kotlinx.coroutines.flow.Flow
import org.donnico.projectv1.stock.data.datasource.StockLocalDataSource
import org.donnico.projectv1.stock.domain.model.StockMovement
import org.donnico.projectv1.stock.domain.repository.StockRepository

class StockRepositoryImpl(
    private val localDataSource: StockLocalDataSource
) : StockRepository {
    override suspend fun registerEntry(movement: StockMovement): Result<Long> =
        localDataSource.registerEntry(movement)

    override suspend fun getMovements(): List<StockMovement> =
        localDataSource.getMovements()

    override fun observeMovements(): Flow<List<StockMovement>> =
        localDataSource.observeMovements()
}
