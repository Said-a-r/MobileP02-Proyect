package org.donnico.projectv1.sales.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {
    @Transaction
    @Query("SELECT * FROM sale ORDER BY timestamp DESC")
    suspend fun getAll(): List<SaleWithItemsEntity>

    @Transaction
    @Query("SELECT * FROM sale ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<SaleWithItemsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: SaleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaleItems(items: List<SaleItemEntity>)
}
