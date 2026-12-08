package org.donnico.projectv1.sales.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.donnico.projectv1.sales.domain.model.Sale
import org.donnico.projectv1.sales.domain.repository.SalesRepository

class ObserveSalesUseCase(
    private val salesRepository: SalesRepository
) {
    operator fun invoke(): Flow<List<Sale>> = salesRepository.observeSales()
}
