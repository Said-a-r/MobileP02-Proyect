package org.donnico.projectv1.product.data.local

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class DemoProductSeedUpgradeTest {
    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val databaseName = "product-upgrade-test.db"

    @Test
    fun upgradingAnOldDatabaseLoadsTheDemoProducts() = runBlocking<Unit> {
        context.deleteDatabase(databaseName)
        // Base creada por una versión vieja de la app (versión 1, sin productos de prueba).
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath(databaseName), null).use { old ->
            old.execSQL("CREATE TABLE product (id TEXT NOT NULL PRIMARY KEY)")
            old.version = 1
        }

        val database = Room.databaseBuilder(context, DonNicoRoomDatabase::class.java, databaseName)
            .addCallback(DemoProductSeedCallback)
            .fallbackToDestructiveMigration(true)
            .build()
        try {
            val names = database.productDao().getAll().map { it.name }.sorted()
            assertEquals(listOf("Bota caballero (ejemplo)", "Sandalia dama (ejemplo)", "Zapatilla urbana (ejemplo)"), names)
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }
}
