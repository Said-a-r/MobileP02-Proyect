package org.donnico.projectv1.product.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import org.donnico.projectv1.auth.data.local.UserDao
import org.donnico.projectv1.auth.data.local.UserEntity
import org.donnico.projectv1.sales.data.local.SaleDao
import org.donnico.projectv1.sales.data.local.SaleEntity
import org.donnico.projectv1.sales.data.local.SaleItemEntity
import org.donnico.projectv1.stock.data.local.StockMovementDao
import org.donnico.projectv1.stock.data.local.StockMovementEntity

@Database(
    entities = [
        ProductEntity::class,
        UserEntity::class,
        SaleEntity::class,
        SaleItemEntity::class,
        StockMovementEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class DonNicoRoomDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun userDao(): UserDao
    abstract fun saleDao(): SaleDao
    abstract fun stockMovementDao(): StockMovementDao
}