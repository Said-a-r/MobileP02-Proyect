package org.donnico.projectv1.auth.data.datasource

import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.model.UserRole

/**
 * Única fuente de las cuentas del sistema. La usan el login y la gestión de empleados,
 * así un empleado creado queda disponible para iniciar sesión.
 */
interface UserLocalDataSource {
    suspend fun seedIfEmpty()

    suspend fun findByCredentials(username: String, password: String): User?

    suspend fun findByUsername(username: String): User?

    suspend fun getByRole(role: UserRole): List<User>

    suspend fun insert(user: User, password: String)

    suspend fun updateName(username: String, name: String)

    suspend fun updatePassword(username: String, password: String)

    suspend fun setActive(username: String, active: Boolean)
}
