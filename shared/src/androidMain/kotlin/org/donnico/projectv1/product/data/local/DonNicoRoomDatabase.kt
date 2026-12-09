package org.donnico.projectv1.product.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import org.donnico.projectv1.auth.data.local.UserDao
import org.donnico.projectv1.auth.data.local.UserEntity

@Database(
    entities = [ProductEntity::class, UserEntity::class],
    version = 2,
    exportSchema = true
)
abstract class DonNicoRoomDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun userDao(): UserDao
}
