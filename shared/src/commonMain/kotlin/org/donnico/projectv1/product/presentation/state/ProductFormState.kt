package org.donnico.projectv1.product.presentation.state

import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.core.format.formatBolivianAmount

data class ProductFormState(
    val original: Product,
    val barcode: String = original.barcode,
    val name: String = original.name,
    val description: String = original.description,
    val price: String = formatBolivianAmount(original.price),
    val costPrice: String = formatBolivianAmount(original.costPrice),
    val stock: String = original.stock.toString(),
    val minStock: String = original.minStock.toString(),
    val stockEdited: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null
)
