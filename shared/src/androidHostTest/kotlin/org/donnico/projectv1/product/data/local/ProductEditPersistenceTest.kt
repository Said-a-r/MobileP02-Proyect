package org.donnico.projectv1.product.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
class ProductEditPersistenceTest {
    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val shoe = ProductEntity("1", "7790000000010", "Zapatilla", "", 350.0, 190.0, 12, 3)
    private val sandal = ProductEntity("2", "7790000000027", "Sandalia", "", 220.0, 115.0, 8, 3)

    private fun openDatabase() =
        Room.databaseBuilder(context, DonNicoRoomDatabase::class.java, "edit-test.db").build()

    @Test
    fun editAndDeleteSurviveReopeningTheDatabase() = runBlocking {
        context.deleteDatabase("edit-test.db")
        var database = openDatabase()
        database.productDao().insertOrReplace(shoe)
        database.productDao().insertOrReplace(sandal)
        database.productDao().updateProduct(shoe.copy(name = "Zapatilla editada", minStock = 5), shoe.stock, false)
        database.productDao().deleteById(sandal.id)
        database.close()

        database = openDatabase()
        try {
            assertEquals(listOf(shoe.copy(name = "Zapatilla editada", minStock = 5)), database.productDao().getAll())
        } finally {
            database.close()
        }
    }

    @Test
    fun updateWithDuplicateBarcodeFailsWithoutRemovingTheOtherProduct() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, DonNicoRoomDatabase::class.java).build()
        try {
            database.productDao().insertOrReplace(shoe)
            database.productDao().insertOrReplace(sandal)

            assertFails { database.productDao().updateProduct(shoe.copy(barcode = sandal.barcode), shoe.stock, false) }

            assertEquals(2L, database.productDao().countProducts())
        } finally {
            database.close()
        }
    }

    @Test
    fun stockAddsAndSubtractsButNeverGoesNegative() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, DonNicoRoomDatabase::class.java).build()
        try {
            val dao = database.productDao()
            dao.insertOrReplace(shoe)

            assertEquals(1, dao.adjustStock(shoe.id, 3))
            assertEquals(1, dao.adjustStock(shoe.id, -15))
            assertEquals(0, dao.adjustStock(shoe.id, -1))
            assertEquals(0, dao.adjustStock("no-existe", 1))

            assertEquals(0L, dao.findByBarcode(shoe.barcode)?.stock)
        } finally {
            database.close()
        }
    }

    @Test
    fun editingOtherFieldsKeepsCurrentStockAndEditingStockDetectsConflict() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, DonNicoRoomDatabase::class.java).build()
        try {
            val dao = database.productDao()
            dao.insertOrReplace(shoe)
            dao.adjustStock(shoe.id, -2)

            assertEquals(1, dao.updateProduct(shoe.copy(name = "Nombre nuevo"), shoe.stock, false))
            assertEquals(10L, dao.findById(shoe.id)?.stock)
            assertEquals("Nombre nuevo", dao.findById(shoe.id)?.name)

            assertEquals(0, dao.updateProduct(shoe.copy(stock = 20), shoe.stock, true))
            assertEquals(10L, dao.findById(shoe.id)?.stock)
        } finally {
            database.close()
        }
    }

    @Test
    fun deletingEveryProductDoesNotRecreateDemoProducts() = runBlocking {
        val databaseName = "product-seed-test.db"
        context.deleteDatabase(databaseName)
        fun openDatabase() = Room.databaseBuilder(context, DonNicoRoomDatabase::class.java, databaseName)
            .addCallback(DemoProductSeedCallback)
            .build()

        var database = openDatabase()
        try {
            assertEquals(3L, database.productDao().countProducts())
            database.productDao().getAll().forEach { database.productDao().deleteById(it.id) }
            assertEquals(0L, database.productDao().countProducts())
        } finally {
            database.close()
        }

        database = openDatabase()
        try {
            assertEquals(0L, database.productDao().countProducts())
            assertNull(database.productDao().findByBarcode("7790000000010"))
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }

    private suspend fun ProductDao.updateProduct(
        product: ProductEntity,
        expectedStock: Long,
        stockEdited: Boolean
    ): Int = update(
        product.id, product.barcode, product.name, product.description,
        product.price, product.costPrice, product.minStock, product.stock, expectedStock, stockEdited
    )
}
