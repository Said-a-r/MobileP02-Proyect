package org.donnico.projectv1.stock.domain.repository

import kotlinx.coroutines.flow.Flow
import org.donnico.projectv1.stock.domain.model.StockMovement

interface StockRepository {
    /**
     * Guarda el movimiento y suma su cantidad al stock del producto en una sola operación atómica.
     * Si algo falla no se guarda ninguno de los dos cambios. Devuelve el stock resultante.
     */
    suspend fun registerEntry(movement: StockMovement): Result<Long>

    suspend fun getMovements(): List<StockMovement>

    fun observeMovements(): Flow<List<StockMovement>>
}
