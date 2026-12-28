package org.donnico.projectv1.di

import android.content.Context
import androidx.room.Room
import org.donnico.projectv1.auth.data.datasource.RoomUserLocalDataSource
import org.donnico.projectv1.auth.data.datasource.PasswordHasher
import org.donnico.projectv1.auth.data.repository.RoomAdminSetupRepository
import org.donnico.projectv1.auth.data.datasource.UserLocalDataSource
import org.donnico.projectv1.auth.domain.repository.AdminSetupRepository
import org.donnico.projectv1.exchange.data.repository.RoomExchangeRepository
import org.donnico.projectv1.exchange.data.security.ExchangeCipher
import org.donnico.projectv1.exchange.domain.repository.ExchangeRepository
import org.donnico.projectv1.product.data.datasource.ProductLocalDataSource
import org.donnico.projectv1.product.data.local.DemoProductSeedCallback
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.donnico.projectv1.product.data.repository.ProductRepositoryImpl
import org.donnico.projectv1.product.domain.repository.ProductRepository
import org.donnico.projectv1.reports.data.export.SalesReportPdfWriter
import org.donnico.projectv1.sales.data.datasource.SalesLocalDataSource
import org.donnico.projectv1.sales.data.repository.SalesRepositoryImpl
import org.donnico.projectv1.sales.domain.repository.SalesRepository
import org.donnico.projectv1.stock.data.datasource.StockLocalDataSource
import org.donnico.projectv1.stock.data.repository.StockRepositoryImpl
import org.donnico.projectv1.stock.domain.repository.StockRepository
import org.koin.dsl.module

actual fun platformDataModule() = module {
    single {
        Room.databaseBuilder(
            get<Context>(),
            DonNicoRoomDatabase::class.java,
            "donnico_room.db"
        ).addCallback(DemoProductSeedCallback).fallbackToDestructiveMigration(true).build()
    }

    single { get<DonNicoRoomDatabase>().productDao() }
    single { get<DonNicoRoomDatabase>().userDao() }
    single { get<DonNicoRoomDatabase>().saleDao() }
    single { get<DonNicoRoomDatabase>().stockMovementDao() }

    single { ProductLocalDataSource(get()) }
    single<ProductRepository> { ProductRepositoryImpl(get()) }

    single { PasswordHasher() }
    single<UserLocalDataSource> { RoomUserLocalDataSource(get(), get()) }
    single<AdminSetupRepository> { RoomAdminSetupRepository(get(), get(), get(), get(), get()) }
    single { SalesReportPdfWriter(get<Context>().contentResolver) }
    single { ExchangeCipher() }
    single<ExchangeRepository> { RoomExchangeRepository(get(), get(), get(), get(), get(), get()) }

    single { SalesLocalDataSource(get(), get(), get(), get()) }
    single<SalesRepository> { SalesRepositoryImpl(get()) }

    single { StockLocalDataSource(get(), get(), get(), get()) }
    single<StockRepository> { StockRepositoryImpl(get()) }
}
