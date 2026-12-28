package org.donnico.projectv1.sales.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import kotlinx.serialization.Serializable

@Entity(
    tableName = "sale",
    indices = [Index(value = ["timestamp"])]
)
@Serializable
data class SaleEntity(
    @PrimaryKey val id: String,
    val timestamp: Long,
    val sellerUsername: String,
    val subtotal: Double,
    val discountAmount: Double,
    val total: Double
)

@Entity(
    tableName = "sale_item",
    indices = [Index(value = ["saleId"])]
)
@Serializable
data class SaleItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val saleId: String,
    val productId: String,
    val productBarcode: String,
    val productName: String,
    val unitPrice: Double,
    val costPrice: Double,
    val quantity: Long,
    val subtotal: Double
)

data class SaleWithItemsEntity(
    @Embedded val sale: SaleEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "saleId"
    )
    val items: List<SaleItemEntity>
)
