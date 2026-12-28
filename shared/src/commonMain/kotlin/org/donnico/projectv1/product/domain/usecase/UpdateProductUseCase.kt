package org.donnico.projectv1.product.domain.usecase

import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.domain.model.ProductUpdateResult
import org.donnico.projectv1.product.domain.repository.ProductRepository

class UpdateProductUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(
        product: Product,
        expectedStock: Long,
        stockEdited: Boolean
    ): ProductUpdateResult {
        val updated = product.copy(
            barcode = product.barcode.trim().replace(" ", ""),
            name = product.name.trim(),
            description = product.description.trim()
        )
        val error = when {
            updated.barcode.isBlank() -> "Ingresa el codigo de barras"
            updated.name.isBlank() -> "Ingresa el nombre del producto"
            !updated.price.isFinite() || updated.price <= 0 -> "Ingresa un precio valido"
            !updated.costPrice.isFinite() || updated.costPrice < 0 -> "Ingresa un costo valido"
            updated.stock < 0 -> "Ingresa un stock valido"
            updated.minStock < 0 -> "Ingresa un stock minimo valido"
            else -> null
        }
        if (error != null) return ProductUpdateResult.Invalid(error)

        val owner = repository.findByBarcode(updated.barcode)
        if (owner != null && owner.id != updated.id) {
            return ProductUpdateResult.Invalid("Este código ya está registrado")
        }
        if (!repository.update(updated, expectedStock, stockEdited)) {
            return ProductUpdateResult.Invalid("El producto cambió; vuelve a abrirlo")
        }
        return ProductUpdateResult.Updated
    }
}
