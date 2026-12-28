package org.donnico.projectv1.exchange.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.donnico.projectv1.auth.data.local.UserEntity
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.model.UserRole
import org.donnico.projectv1.exchange.data.security.ExchangeCipher
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.donnico.projectv1.product.data.local.ProductEntity
import org.donnico.projectv1.sales.data.local.SaleEntity
import org.donnico.projectv1.sales.data.local.SaleItemEntity
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class RoomExchangeRepositoryTest {
    private val admin = User("dueno", "Dueño", UserRole.ADMIN, true, "2026-01-01")
    private val seller = User("vendedor", "Vendedor", UserRole.EMPLOYEE, true, "2026-01-01")
    private val passphrase = "clave-segura"

    @Test
    fun sellerSaleMergesOnceAndSnapshotReturnsToSeller() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val ownerDb = Room.inMemoryDatabaseBuilder(context, DonNicoRoomDatabase::class.java).build()
        val sellerDb = Room.inMemoryDatabaseBuilder(context, DonNicoRoomDatabase::class.java).build()
        try {
            ownerDb.userDao().insert(UserEntity("dueno", "Dueño", "hash", "ADMIN", true, "2026-01-01"))
            ownerDb.userDao().insert(UserEntity("vendedor", "Vendedor", "hash", "EMPLOYEE", true, "2026-01-01"))
            ownerDb.productDao().insertOrReplace(ProductEntity("p1", "111", "Zapato", "", 10.0, 5.0, 10, 1))
            val owner = repository(ownerDb)
            val local = repository(sellerDb)

            assertTrue(local.import(null, owner.export(admin, passphrase), passphrase).isSuccess)
            sellerDb.productDao().adjustStock("p1", -2)
            addSale(sellerDb, "s1", 2)

            val changes = local.export(seller, passphrase)
            assertTrue(owner.import(admin, changes, passphrase).isSuccess)
            assertEquals(8L, ownerDb.productDao().findById("p1")?.stock)
            assertTrue(owner.import(admin, changes, passphrase).isSuccess)
            assertEquals(8L, ownerDb.productDao().findById("p1")?.stock)
            assertEquals(1, ownerDb.saleDao().getAll().size)

            assertTrue(local.import(seller, owner.export(admin, passphrase), passphrase).isSuccess)
            assertEquals(8L, sellerDb.productDao().findById("p1")?.stock)

            sellerDb.productDao().adjustStock("p1", -1)
            addSale(sellerDb, "s2", 1)
            assertTrue(local.import(seller, owner.export(admin, passphrase), passphrase).isFailure)
            assertEquals(7L, sellerDb.productDao().findById("p1")?.stock)
        } finally {
            ownerDb.close()
            sellerDb.close()
        }
    }

    private fun repository(db: DonNicoRoomDatabase) = RoomExchangeRepository(
        db, db.productDao(), db.userDao(), db.saleDao(), db.stockMovementDao(), ExchangeCipher()
    )

    private suspend fun addSale(db: DonNicoRoomDatabase, id: String, quantity: Long) {
        db.saleDao().insertSale(SaleEntity(id, 1000L, seller.username, quantity * 10.0, 0.0, quantity * 10.0))
        db.saleDao().insertSaleItems(
            listOf(SaleItemEntity(saleId = id, productId = "p1", productBarcode = "111", productName = "Zapato", unitPrice = 10.0, costPrice = 5.0, quantity = quantity, subtotal = quantity * 10.0))
        )
    }
}
