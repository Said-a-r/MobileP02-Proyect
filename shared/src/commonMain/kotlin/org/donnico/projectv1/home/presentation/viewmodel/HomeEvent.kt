package org.donnico.projectv1.home.presentation.viewmodel

import org.donnico.projectv1.home.presentation.state.HomeSection

sealed interface HomeEvent {
    data class SectionSelected(val section: HomeSection) : HomeEvent
    data class ShowProduct(val barcode: String) : HomeEvent
}
