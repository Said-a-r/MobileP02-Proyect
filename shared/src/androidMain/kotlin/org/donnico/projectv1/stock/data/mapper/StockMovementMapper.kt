package org.donnico.projectv1.stock.data.mapper

import org.donnico.projectv1.stock.data.local.StockMovementEntity
import org.donnico.projectv1.stock.domain.model.StockGender
import org.donnico.projectv1.stock.domain.model.StockMovement

fun StockMovementEntity.toDomain(): StockMovement = StockMovement(
    id = id,
    productId = productId,
    productBarcode = productBarcode,
    productName = productName,
    quantity = quantity,
    gender = StockGender.valueOf(gender),
    size = size,
    username = username,
    userDisplayName = userDisplayName,
    timestamp = timestamp
)

fun StockMovement.toEntity(): StockMovementEntity = StockMovementEntity(
    id = id,
    productId = productId,
    productBarcode = productBarcode,
    productName = productName,
    quantity = quantity,
    gender = gender.name,
    size = size,
    username = username,
    userDisplayName = userDisplayName,
    timestamp = timestamp
)
