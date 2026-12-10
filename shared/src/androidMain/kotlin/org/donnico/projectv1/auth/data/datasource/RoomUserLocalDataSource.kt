package org.donnico.projectv1.auth.data.datasource

import org.donnico.projectv1.auth.data.local.UserDao
import org.donnico.projectv1.auth.data.mapper.toDomain
import org.donnico.projectv1.auth.data.mapper.toEntity
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.model.UserRole

class RoomUserLocalDataSource(
    private val userDao: UserDao
) : UserLocalDataSource {
    override suspend fun seedIfEmpty() {
        if (userDao.countUsers() > 0L) return
        DemoAccounts.all.forEach { insert(it.user, it.password) }
    }

    override suspend fun findByCredentials(username: String, password: String): User? =
        userDao.findByUsername(username)?.takeIf { it.password == password }?.toDomain()

    override suspend fun findByUsername(username: String): User? =
        userDao.findByUsername(username)?.toDomain()

    override suspend fun getByRole(role: UserRole): List<User> =
        userDao.getByRole(role.name).map { it.toDomain() }

    override suspend fun insert(user: User, password: String) {
        userDao.insert(user.toEntity(password))
    }

    override suspend fun updateName(username: String, name: String) {
        userDao.updateName(username, name)
    }

    override suspend fun updatePassword(username: String, password: String) {
        userDao.updatePassword(username, password)
    }

    override suspend fun setActive(username: String, active: Boolean) {
        userDao.setActive(username, active)
    }
}
