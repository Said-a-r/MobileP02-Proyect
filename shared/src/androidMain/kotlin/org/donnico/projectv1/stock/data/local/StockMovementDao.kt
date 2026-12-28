package org.donnico.projectv1.stock.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StockMovementDao {
    @Query("SELECT * FROM stock_movement ORDER BY timestamp DESC")
    suspend fun getAll(): List<StockMovementEntity>

    @Query("SELECT * FROM stock_movement ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<StockMovementEntity>>

    @Query("SELECT * FROM stock_movement WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): StockMovementEntity?

    @Query("DELETE FROM stock_movement")
    suspend fun deleteAll()

    // ABORT: un id repetido falla y la transacción completa se revierte (no se suma stock dos veces).
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(movement: StockMovementEntity)

    @Query("UPDATE stock_movement SET username = :newUsername, userDisplayName = :newUsername WHERE username = :oldUsername")
    suspend fun renameUser(oldUsername: String, newUsername: String)
}
