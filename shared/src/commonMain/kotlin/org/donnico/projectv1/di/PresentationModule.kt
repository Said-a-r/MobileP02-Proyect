package org.donnico.projectv1.di

import org.donnico.projectv1.auth.presentation.viewmodel.LoginViewModel
import org.donnico.projectv1.product.presentation.viewmodel.ProductRegistrationViewModel
import org.donnico.projectv1.scanner.presentation.viewmodel.ProductScannerViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presentationModule = module {
    viewModelOf(::LoginViewModel)
    viewModelOf(::ProductScannerViewModel)
    viewModelOf(::ProductRegistrationViewModel)
}
