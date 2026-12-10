package org.donnico.projectv1.product.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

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
        database.productDao().update(shoe.copy(name = "Zapatilla editada"))
        database.productDao().deleteById(sandal.id)
        database.close()

        database = openDatabase()
        try {
            assertEquals(listOf(shoe.copy(name = "Zapatilla editada")), database.productDao().getAll())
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

            assertFails { database.productDao().update(shoe.copy(barcode = sandal.barcode)) }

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
}
