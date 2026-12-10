package org.donnico.projectv1.di

import android.content.Context
import androidx.room.Room
import org.donnico.projectv1.auth.data.datasource.RoomUserLocalDataSource
import org.donnico.projectv1.auth.data.datasource.UserLocalDataSource
import org.donnico.projectv1.product.data.datasource.ProductLocalDataSource
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.donnico.projectv1.product.data.repository.ProductRepositoryImpl
import org.donnico.projectv1.product.domain.repository.ProductRepository
import org.koin.dsl.module

actual fun platformDataModule() = module {
    single {
        Room.databaseBuilder(
            get<Context>(),
            DonNicoRoomDatabase::class.java,
            "donnico_room.db"
        ).fallbackToDestructiveMigration().build()
    }

    single { get<DonNicoRoomDatabase>().productDao() }
    single { get<DonNicoRoomDatabase>().userDao() }
    single { ProductLocalDataSource(get()) }
    single<ProductRepository> { ProductRepositoryImpl(get()) }
    single<UserLocalDataSource> { RoomUserLocalDataSource(get()) }
}
