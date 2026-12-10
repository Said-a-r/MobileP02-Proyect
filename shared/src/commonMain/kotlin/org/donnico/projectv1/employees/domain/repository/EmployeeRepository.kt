package org.donnico.projectv1.employees.domain.repository

import org.donnico.projectv1.auth.domain.model.User

interface EmployeeRepository {
    suspend fun getAll(): List<User>

    suspend fun exists(username: String): Boolean

    suspend fun create(name: String, username: String, password: String): User

    suspend fun updateName(username: String, name: String)

    suspend fun updatePassword(username: String, password: String)

    suspend fun setActive(username: String, active: Boolean)
}
