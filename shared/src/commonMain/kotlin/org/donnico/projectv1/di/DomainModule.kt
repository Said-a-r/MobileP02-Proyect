package org.donnico.projectv1.di

import org.donnico.projectv1.auth.domain.usecase.LoginUseCase
import org.donnico.projectv1.auth.domain.usecase.LogoutUseCase
import org.donnico.projectv1.auth.domain.usecase.ObserveSessionUseCase
import org.donnico.projectv1.product.domain.usecase.FindProductByBarcodeUseCase
import org.donnico.projectv1.product.domain.usecase.SaveProductUseCase
import org.donnico.projectv1.product.domain.usecase.ListProductsUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val domainModule = module {
    singleOf(::LoginUseCase)
    singleOf(::LogoutUseCase)
    singleOf(::ObserveSessionUseCase)
    singleOf(::FindProductByBarcodeUseCase)
    singleOf(::SaveProductUseCase)
    singleOf(::ListProductsUseCase)
}
