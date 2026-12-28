package org.donnico.projectv1.exchange.data.dto

import kotlinx.serialization.Serializable
import org.donnico.projectv1.auth.data.local.UserEntity
import org.donnico.projectv1.product.data.local.ProductEntity
import org.donnico.projectv1.sales.data.local.SaleEntity
import org.donnico.projectv1.sales.data.local.SaleItemEntity
import org.donnico.projectv1.stock.data.local.StockMovementEntity

@Serializable
data class ExchangeArchive(
    val version: Int = 1,
    val kind: String,
    val sourceUsername: String,
    val generatedAt: Long,
    val products: List<ProductEntity> = emptyList(),
    val users: List<UserEntity> = emptyList(),
    val sales: List<SaleArchive> = emptyList(),
    val movements: List<StockMovementEntity> = emptyList(),
)

@Serializable
data class SaleArchive(val sale: SaleEntity, val items: List<SaleItemEntity>)
