package org.donnico.projectv1.di

import org.donnico.projectv1.auth.data.datasource.InMemoryUserLocalDataSource
import org.donnico.projectv1.auth.data.datasource.UserLocalDataSource
import org.koin.dsl.module

actual fun platformDataModule() = module {
    single<UserLocalDataSource> { InMemoryUserLocalDataSource() }
}
