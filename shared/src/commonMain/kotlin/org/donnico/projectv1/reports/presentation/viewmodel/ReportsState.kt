package org.donnico.projectv1.reports.presentation.viewmodel

import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.sales.domain.model.Sale

data class ReportsState(
    val currentUser: User? = null,
    val sales: List<Sale> = emptyList(),
    val products: List<Product> = emptyList(),
    val sellerUsernames: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)
