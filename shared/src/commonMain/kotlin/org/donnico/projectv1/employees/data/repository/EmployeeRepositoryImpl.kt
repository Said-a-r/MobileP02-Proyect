package org.donnico.projectv1.employees.data.repository

import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.donnico.projectv1.auth.data.datasource.UserLocalDataSource
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.model.UserRole
import org.donnico.projectv1.employees.domain.repository.EmployeeRepository

/**
 * Trabaja sobre las mismas cuentas que usa el login: un empleado creado aquí
 * puede iniciar sesión de inmediato.
 */
class EmployeeRepositoryImpl(
    private val dataSource: UserLocalDataSource,
    private val today: () -> String = { Clock.System.todayIn(TimeZone.currentSystemDefault()).toString() }
) : EmployeeRepository {
    override suspend fun getAll(): List<User> {
        dataSource.seedIfEmpty()
        return dataSource.getByRole(UserRole.EMPLOYEE)
    }

    override suspend fun exists(username: String): Boolean {
        dataSource.seedIfEmpty()
        return dataSource.findByUsername(username) != null
    }

    override suspend fun create(name: String, username: String, password: String): User {
        val user = User(
            username = username,
            name = name,
            role = UserRole.EMPLOYEE,
            active = true,
            createdAt = today()
        )
        dataSource.insert(user, password)
        return user
    }

    override suspend fun updateName(username: String, name: String) {
        dataSource.updateName(username, name)
    }

    override suspend fun updatePassword(username: String, password: String) {
        dataSource.updatePassword(username, password)
    }

    override suspend fun setActive(username: String, active: Boolean) {
        dataSource.setActive(username, active)
    }
}
