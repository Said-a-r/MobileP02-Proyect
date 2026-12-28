package org.donnico.projectv1.auth.data.repository

import org.donnico.projectv1.auth.data.datasource.InMemoryUserLocalDataSource
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.model.UserRole
import org.donnico.projectv1.auth.domain.repository.AdminSetupRepository

class InMemoryAdminSetupRepository(private val users: InMemoryUserLocalDataSource) : AdminSetupRepository {
    override suspend fun needsSetup(): Boolean = users.getByRole(UserRole.ADMIN).isEmpty()

    override suspend fun configure(
        username: String,
        password: String,
        currentUsername: String?,
        currentPassword: String,
    ): Result<Unit> = runCatching {
        val admin = users.getByRole(UserRole.ADMIN).singleOrNull()
        if (admin == null) {
            users.insert(User(username, username, UserRole.ADMIN, true, ""), password)
        } else {
            require(currentUsername == admin.username && users.findByCredentials(admin.username, currentPassword) != null) {
                "Contraseña actual incorrecta"
            }
            users.replaceAdmin(admin.username, username, password)
        }
    }
}
