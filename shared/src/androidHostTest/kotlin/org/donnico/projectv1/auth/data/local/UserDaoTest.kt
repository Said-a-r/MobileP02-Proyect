package org.donnico.projectv1.auth.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.donnico.projectv1.auth.data.datasource.RoomUserLocalDataSource
import org.donnico.projectv1.auth.data.datasource.PasswordHasher
import org.donnico.projectv1.auth.data.datasource.DemoAccounts
import org.donnico.projectv1.auth.domain.model.UserRole
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
class UserDaoTest {
    @Test
    fun seedsDemoAccountsAndUpdatesThem() = runBlocking<Unit> {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val database = Room.inMemoryDatabaseBuilder(context, DonNicoRoomDatabase::class.java).build()

        try {
            val dataSource = RoomUserLocalDataSource(database.userDao(), PasswordHasher())
            DemoAccounts.all.forEach { dataSource.insert(it.user, it.password) }
            dataSource.seedIfEmpty()
            assertFalse(database.userDao().getAll().any { it.password == "admin123" || it.password == "emp123" })

            assertEquals(3L, database.userDao().countUsers())
            assertEquals(UserRole.ADMIN, dataSource.findByCredentials("admin", "admin123")?.role)
            assertNull(dataSource.findByCredentials("admin", "mala"))
            assertEquals(listOf("Ana López", "Juan Pérez"), dataSource.getByRole(UserRole.EMPLOYEE).map { it.name })

            dataSource.updatePassword("juan", "nueva123")
            dataSource.setActive("juan", false)

            val juan = assertNotNull(dataSource.findByCredentials("juan", "nueva123"))
            assertFalse(juan.active)
        } finally {
            database.close()
        }
    }
}
