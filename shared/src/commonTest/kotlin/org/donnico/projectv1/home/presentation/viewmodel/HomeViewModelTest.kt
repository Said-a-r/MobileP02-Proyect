package org.donnico.projectv1.home.presentation.viewmodel

import kotlin.test.Test
import kotlin.test.assertEquals
import org.donnico.projectv1.home.presentation.state.HomeSection

class HomeViewModelTest {
    @Test
    fun showingProductOpensManagementWithBarcodeInSearch() {
        val viewModel = HomeViewModel()

        viewModel.emitEvent(HomeEvent.ShowProduct("7790000000010"))

        assertEquals(HomeSection.MANAGEMENT, viewModel.state.value.selectedSection)
        assertEquals("7790000000010", viewModel.state.value.managementSearch)
    }

    @Test
    fun selectingSectionClearsPreviousProductSearch() {
        val viewModel = HomeViewModel()
        viewModel.emitEvent(HomeEvent.ShowProduct("7790000000010"))

        viewModel.emitEvent(HomeEvent.SectionSelected(HomeSection.SCANNER))

        assertEquals(HomeSection.SCANNER, viewModel.state.value.selectedSection)
        assertEquals("", viewModel.state.value.managementSearch)
    }
}
