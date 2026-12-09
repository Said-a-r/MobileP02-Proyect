package org.donnico.projectv1.di

import org.donnico.projectv1.auth.domain.usecase.LoginUseCase
import org.donnico.projectv1.product.domain.usecase.FindProductByBarcodeUseCase
import org.donnico.projectv1.product.domain.usecase.SaveProductUseCase
import org.donnico.projectv1.product.domain.usecase.ListProductsUseCase
import org.donnico.projectv1.sales.domain.usecase.CalculateSaleTotalsUseCase
import org.donnico.projectv1.sales.domain.usecase.CheckoutSaleUseCase
import org.donnico.projectv1.sales.domain.usecase.GetSalesUseCase
import org.donnico.projectv1.sales.domain.usecase.ObserveSalesUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val domainModule = module {
    singleOf(::LoginUseCase)
    singleOf(::FindProductByBarcodeUseCase)
    singleOf(::SaveProductUseCase)
    singleOf(::ListProductsUseCase)
    singleOf(::CalculateSaleTotalsUseCase)
    singleOf(::CheckoutSaleUseCase)
    singleOf(::GetSalesUseCase)
    singleOf(::ObserveSalesUseCase)
}
