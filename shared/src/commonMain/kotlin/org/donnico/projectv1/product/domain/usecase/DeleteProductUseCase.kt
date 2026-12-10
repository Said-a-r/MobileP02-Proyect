package org.donnico.projectv1.product.domain.usecase

import org.donnico.projectv1.product.domain.repository.ProductRepository

class DeleteProductUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(productId: String) {
        repository.delete(productId)
    }
}
