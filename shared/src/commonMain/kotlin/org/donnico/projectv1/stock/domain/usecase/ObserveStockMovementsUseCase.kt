package org.donnico.projectv1.stock.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.donnico.projectv1.stock.domain.model.StockMovement
import org.donnico.projectv1.stock.domain.repository.StockRepository

class ObserveStockMovementsUseCase(
    private val repository: StockRepository
) {
    operator fun invoke(): Flow<List<StockMovement>> = repository.observeMovements()
}
