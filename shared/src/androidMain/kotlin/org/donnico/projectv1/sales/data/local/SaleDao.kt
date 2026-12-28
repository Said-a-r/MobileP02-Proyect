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

    @Transaction
    @Query("SELECT * FROM sale WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): SaleWithItemsEntity?

    @Query("DELETE FROM sale_item")
    suspend fun deleteAllItems()

    @Query("DELETE FROM sale")
    suspend fun deleteAllSales()

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSale(sale: SaleEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSaleItems(items: List<SaleItemEntity>)

    @Query("UPDATE sale SET sellerUsername = :newUsername WHERE sellerUsername = :oldUsername")
    suspend fun renameSeller(oldUsername: String, newUsername: String)
}
