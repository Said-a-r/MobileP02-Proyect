package org.donnico.projectv1.di

import org.donnico.projectv1.auth.data.datasource.InMemoryUserLocalDataSource
import org.donnico.projectv1.auth.data.datasource.UserLocalDataSource
import org.donnico.projectv1.auth.data.repository.InMemoryAdminSetupRepository
import org.donnico.projectv1.auth.domain.repository.AdminSetupRepository
import org.donnico.projectv1.exchange.data.repository.IosExchangeRepository
import org.donnico.projectv1.exchange.domain.repository.ExchangeRepository
import org.koin.dsl.module

actual fun platformDataModule() = module {
    single { InMemoryUserLocalDataSource(seedDemos = false) }
    single<UserLocalDataSource> { get<InMemoryUserLocalDataSource>() }
    single<AdminSetupRepository> { InMemoryAdminSetupRepository(get()) }
    single<ExchangeRepository> { IosExchangeRepository() }
}
