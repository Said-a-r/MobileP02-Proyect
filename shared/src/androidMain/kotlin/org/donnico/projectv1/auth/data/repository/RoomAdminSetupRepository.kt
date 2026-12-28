package org.donnico.projectv1.auth.data.repository

import androidx.room.withTransaction
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.donnico.projectv1.auth.data.datasource.PasswordHasher
import org.donnico.projectv1.auth.data.local.UserDao
import org.donnico.projectv1.auth.data.local.UserEntity
import org.donnico.projectv1.auth.domain.repository.AdminSetupRepository
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.donnico.projectv1.sales.data.local.SaleDao
import org.donnico.projectv1.stock.data.local.StockMovementDao

class RoomAdminSetupRepository(
    private val database: DonNicoRoomDatabase,
    private val userDao: UserDao,
    private val saleDao: SaleDao,
    private val stockDao: StockMovementDao,
    private val hasher: PasswordHasher,
) : AdminSetupRepository {
    override suspend fun needsSetup(): Boolean = userDao.findAdmin() == null

    override suspend fun configure(
        username: String,
        password: String,
        currentUsername: String?,
        currentPassword: String,
    ): Result<Unit> = runCatching {
        database.withTransaction {
            val existing = userDao.findAdmin()
            val owner = userDao.findByUsername(username)
            require(owner == null || owner.username == existing?.username) { "El usuario ya existe" }
            if (existing == null) {
                require(currentUsername == null) { "La configuración inicial ya terminó" }
                userDao.insert(
                    UserEntity(username, username, hasher.hash(password), "ADMIN", true,
                        Clock.System.todayIn(TimeZone.currentSystemDefault()).toString())
                )
            } else {
                require(existing.username == currentUsername && hasher.verify(currentPassword, existing.password)) {
                    "Contraseña actual incorrecta"
                }
                userDao.updateAdminCredentials(existing.username, username, hasher.hash(password))
                saleDao.renameSeller(existing.username, username)
                stockDao.renameUser(existing.username, username)
            }
        }
    }
}
