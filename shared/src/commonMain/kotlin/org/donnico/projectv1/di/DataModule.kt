package org.donnico.projectv1.di

import org.donnico.projectv1.auth.data.repository.AuthRepositoryImpl
import org.donnico.projectv1.auth.domain.repository.AuthRepository
import org.donnico.projectv1.employees.data.repository.EmployeeRepositoryImpl
import org.donnico.projectv1.employees.domain.repository.EmployeeRepository
import org.koin.dsl.module

val dataModule = module {
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<EmployeeRepository> { EmployeeRepositoryImpl(get()) }
}
