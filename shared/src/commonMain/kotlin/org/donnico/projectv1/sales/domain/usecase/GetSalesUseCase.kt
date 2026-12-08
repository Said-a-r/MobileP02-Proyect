package org.donnico.projectv1.sales.domain.usecase

import org.donnico.projectv1.sales.domain.model.Sale
import org.donnico.projectv1.sales.domain.repository.SalesRepository

class GetSalesUseCase(
    private val salesRepository: SalesRepository
) {
    suspend operator fun invoke(): List<Sale> = salesRepository.getSales()
}
