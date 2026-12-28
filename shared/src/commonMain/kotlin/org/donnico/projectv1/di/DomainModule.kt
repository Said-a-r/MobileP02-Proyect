package org.donnico.projectv1.di

import org.donnico.projectv1.auth.domain.usecase.LoginUseCase
import org.donnico.projectv1.auth.domain.usecase.ConfigureAdminUseCase
import org.donnico.projectv1.auth.domain.usecase.LogoutUseCase
import org.donnico.projectv1.auth.domain.usecase.ObserveSessionUseCase
import org.donnico.projectv1.employees.domain.usecase.CreateEmployeeUseCase
import org.donnico.projectv1.employees.domain.usecase.ListEmployeesUseCase
import org.donnico.projectv1.employees.domain.usecase.SetEmployeeActiveUseCase
import org.donnico.projectv1.employees.domain.usecase.UpdateEmployeeUseCase
import org.donnico.projectv1.exchange.domain.usecase.ExchangeFilesUseCase
import org.donnico.projectv1.product.domain.usecase.FindProductByBarcodeUseCase
import org.donnico.projectv1.product.domain.usecase.SaveProductUseCase
import org.donnico.projectv1.product.domain.usecase.ListProductsUseCase
import org.donnico.projectv1.sales.domain.usecase.CalculateSaleTotalsUseCase
import org.donnico.projectv1.sales.domain.usecase.CheckoutSaleUseCase
import org.donnico.projectv1.sales.domain.usecase.GetSalesUseCase
import org.donnico.projectv1.sales.domain.usecase.ObserveSalesUseCase
import org.donnico.projectv1.stock.domain.usecase.ObserveStockMovementsUseCase
import org.donnico.projectv1.stock.domain.usecase.RegisterStockEntryUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val domainModule = module {
    singleOf(::ConfigureAdminUseCase)
    singleOf(::ExchangeFilesUseCase)
    singleOf(::LoginUseCase)
    singleOf(::LogoutUseCase)
    singleOf(::ObserveSessionUseCase)
    singleOf(::ListEmployeesUseCase)
    singleOf(::CreateEmployeeUseCase)
    singleOf(::UpdateEmployeeUseCase)
    singleOf(::SetEmployeeActiveUseCase)
    singleOf(::FindProductByBarcodeUseCase)
    singleOf(::SaveProductUseCase)
    singleOf(::ListProductsUseCase)
    singleOf(::CalculateSaleTotalsUseCase)
    singleOf(::CheckoutSaleUseCase)
    singleOf(::GetSalesUseCase)
    singleOf(::ObserveSalesUseCase)
    singleOf(::RegisterStockEntryUseCase)
    singleOf(::ObserveStockMovementsUseCase)
}
