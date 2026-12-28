package org.donnico.projectv1.home.presentation.viewmodel

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.donnico.projectv1.auth.domain.model.UserRole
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

    @Test
    fun adminSeesAllCurrentSections() {
        val sections = HomeSection.forRole(UserRole.ADMIN)

        assertTrue(HomeSection.DASHBOARD in sections)
        assertTrue(HomeSection.REPORTS in sections)
        assertFalse(HomeSection.MY_SALES.isAllowedFor(UserRole.ADMIN))
        assertTrue(HomeSection.SALE in sections)
        assertTrue(HomeSection.MANAGEMENT in sections)
        assertTrue(HomeSection.SCANNER in sections)
        assertTrue(HomeSection.REGISTRATION in sections)
        assertTrue(HomeSection.STOCK in sections)
        assertTrue(HomeSection.EMPLOYEES in sections)
        assertTrue(HomeSection.ADMIN_ACCOUNT in sections)
        assertTrue(HomeSection.EXCHANGE in sections)
    }

    @Test
    fun employeeOnlySeesAllowedSections() {
        val sections = HomeSection.forRole(UserRole.EMPLOYEE)

        assertEquals(
            listOf(
                HomeSection.DASHBOARD,
                HomeSection.SALE,
                HomeSection.SCANNER,
                HomeSection.STOCK,
                HomeSection.EXCHANGE,
                HomeSection.MY_SALES,
            ),
            sections
        )
        assertFalse(HomeSection.MANAGEMENT.isAllowedFor(UserRole.EMPLOYEE))
        assertFalse(HomeSection.REGISTRATION.isAllowedFor(UserRole.EMPLOYEE))
        assertFalse(HomeSection.EMPLOYEES.isAllowedFor(UserRole.EMPLOYEE))
        assertFalse(HomeSection.REPORTS.isAllowedFor(UserRole.EMPLOYEE))
        assertFalse(HomeSection.ADMIN_ACCOUNT.isAllowedFor(UserRole.EMPLOYEE))
    }
}
