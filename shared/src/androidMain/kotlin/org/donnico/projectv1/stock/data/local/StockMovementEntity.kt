package org.donnico.projectv1.stock.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_movement",
    indices = [Index(value = ["timestamp"]), Index(value = ["productId"])]
)
data class StockMovementEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val productBarcode: String,
    val productName: String,
    val quantity: Long,
    val gender: String,
    val size: String,
    val username: String,
    val userDisplayName: String,
    val timestamp: Long
)
