package org.donnico.projectv1.product.domain.model

sealed interface ProductUpdateResult {
    data object Updated : ProductUpdateResult
    data class Invalid(val message: String) : ProductUpdateResult
}
