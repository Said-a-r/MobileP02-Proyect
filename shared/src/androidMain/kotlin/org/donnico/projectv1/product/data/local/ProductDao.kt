package org.donnico.projectv1.product.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ProductDao {
    @Query("SELECT * FROM product WHERE barcode = :barcode LIMIT 1")
    suspend fun findByBarcode(barcode: String): ProductEntity?

    @Query("SELECT * FROM product WHERE id = :productId LIMIT 1")
    suspend fun findById(productId: String): ProductEntity?

    @Query("SELECT * FROM product ORDER BY name COLLATE NOCASE")
    suspend fun getAll(): List<ProductEntity>

    @Query("DELETE FROM product")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM product")
    suspend fun countProducts(): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(product: ProductEntity)

    // Conserva el stock actual si el formulario no lo cambió. Si lo cambió, evita pisar otro movimiento.
    @Query("""
        UPDATE product SET barcode = :barcode, name = :name, description = :description,
            price = :price, costPrice = :costPrice, minStock = :minStock,
            stock = CASE WHEN :stockEdited THEN :stock ELSE stock END
        WHERE id = :id AND (NOT :stockEdited OR stock = :expectedStock)
    """)
    suspend fun update(
        id: String,
        barcode: String,
        name: String,
        description: String,
        price: Double,
        costPrice: Double,
        minStock: Long,
        stock: Long,
        expectedStock: Long,
        stockEdited: Boolean
    ): Int

    @Query("DELETE FROM product WHERE id = :productId")
    suspend fun deleteById(productId: String)

    // Una sola sentencia: el stock nunca queda negativo. Devuelve las filas cambiadas (0 o 1).
    @Query("UPDATE product SET stock = stock + :delta WHERE id = :productId AND stock + :delta >= 0")
    suspend fun adjustStock(productId: String, delta: Long): Int
}
