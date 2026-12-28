package org.donnico.projectv1.di

import org.donnico.projectv1.auth.presentation.viewmodel.LoginViewModel
import org.donnico.projectv1.auth.presentation.viewmodel.AdminSetupViewModel
import org.donnico.projectv1.auth.presentation.viewmodel.SessionViewModel
import org.donnico.projectv1.employees.presentation.viewmodel.EmployeesViewModel
import org.donnico.projectv1.home.presentation.viewmodel.HomeViewModel
import org.donnico.projectv1.product.presentation.viewmodel.ProductRegistrationViewModel
import org.donnico.projectv1.product.presentation.viewmodel.ProductManagementViewModel
import org.donnico.projectv1.reports.presentation.viewmodel.ReportsViewModel
import org.donnico.projectv1.scanner.presentation.viewmodel.ProductScannerViewModel
import org.donnico.projectv1.sales.presentation.viewmodel.SalesViewModel
import org.donnico.projectv1.stock.presentation.viewmodel.StockViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presentationModule = module {
    viewModelOf(::AdminSetupViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::SessionViewModel)
    viewModelOf(::EmployeesViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::ProductScannerViewModel)
    viewModelOf(::ProductRegistrationViewModel)
    viewModelOf(::ProductManagementViewModel)
    viewModelOf(::SalesViewModel)
    viewModelOf(::StockViewModel)
    viewModelOf(::ReportsViewModel)
}
