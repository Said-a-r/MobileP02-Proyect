package org.donnico.projectv1.product.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface ProductDao {
    @Query("SELECT * FROM product WHERE barcode = :barcode LIMIT 1")
    suspend fun findByBarcode(barcode: String): ProductEntity?

    @Query("SELECT * FROM product ORDER BY name COLLATE NOCASE")
    suspend fun getAll(): List<ProductEntity>

    @Query("SELECT COUNT(*) FROM product")
    suspend fun countProducts(): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(product: ProductEntity)

    // ABORT: un codigo repetido debe fallar, nunca reemplazar al otro producto.
    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun update(product: ProductEntity): Int

    @Query("DELETE FROM product WHERE id = :productId")
    suspend fun deleteById(productId: String)

    // Una sola sentencia: el stock nunca queda negativo. Devuelve las filas cambiadas (0 o 1).
    @Query("UPDATE product SET stock = stock + :delta WHERE id = :productId AND stock + :delta >= 0")
    suspend fun adjustStock(productId: String, delta: Long): Int
}
