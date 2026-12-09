package org.donnico.projectv1.sales.data.mapper

import org.donnico.projectv1.sales.data.local.SaleEntity
import org.donnico.projectv1.sales.data.local.SaleItemEntity
import org.donnico.projectv1.sales.data.local.SaleWithItemsEntity
import org.donnico.projectv1.sales.domain.model.Sale
import org.donnico.projectv1.sales.domain.model.SaleItem

fun SaleWithItemsEntity.toDomain(): Sale = Sale(
    id = sale.id,
    timestamp = sale.timestamp,
    sellerUsername = sale.sellerUsername,
    items = items.map { it.toDomain() },
    subtotal = sale.subtotal,
    discountAmount = sale.discountAmount,
    total = sale.total
)

fun SaleItemEntity.toDomain(): SaleItem = SaleItem(
    productId = productId,
    productBarcode = productBarcode,
    productName = productName,
    unitPrice = unitPrice,
    costPrice = costPrice,
    quantity = quantity,
    subtotal = subtotal
)

fun Sale.toEntity(): SaleEntity = SaleEntity(
    id = id,
    timestamp = timestamp,
    sellerUsername = sellerUsername,
    subtotal = subtotal,
    discountAmount = discountAmount,
    total = total
)

fun SaleItem.toEntity(saleId: String): SaleItemEntity = SaleItemEntity(
    saleId = saleId,
    productId = productId,
    productBarcode = productBarcode,
    productName = productName,
    unitPrice = unitPrice,
    costPrice = costPrice,
    quantity = quantity,
    subtotal = subtotal
)
