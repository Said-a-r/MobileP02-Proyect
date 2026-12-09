package org.donnico.projectv1.product.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import org.donnico.projectv1.sales.data.local.SaleEntity
import org.donnico.projectv1.sales.data.local.SaleItemEntity
import org.donnico.projectv1.sales.data.local.SaleDao

@Database(
    entities = [ProductEntity::class, SaleEntity::class, SaleItemEntity::class],
    version = 2,
    exportSchema = true
)
abstract class DonNicoRoomDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun saleDao(): SaleDao
}
