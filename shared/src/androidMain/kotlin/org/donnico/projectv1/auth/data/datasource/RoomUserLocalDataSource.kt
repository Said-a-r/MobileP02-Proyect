package org.donnico.projectv1.auth.data.datasource

import org.donnico.projectv1.auth.data.local.UserDao
import org.donnico.projectv1.auth.data.mapper.toDomain
import org.donnico.projectv1.auth.data.mapper.toEntity
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.model.UserRole

class RoomUserLocalDataSource(
    private val userDao: UserDao,
    private val passwordHasher: PasswordHasher,
) : UserLocalDataSource {
    override suspend fun seedIfEmpty() {
        userDao.getAll().filterNot { passwordHasher.isHashed(it.password) }.forEach {
            userDao.updatePassword(it.username, passwordHasher.hash(it.password))
        }
    }

    override suspend fun findByCredentials(username: String, password: String): User? {
        val stored = userDao.findByUsername(username) ?: return null
        if (!passwordHasher.verify(password, stored.password)) return null
        if (!passwordHasher.isHashed(stored.password)) {
            userDao.updatePassword(stored.username, passwordHasher.hash(password))
        }
        return stored.toDomain()
    }

    override suspend fun findByUsername(username: String): User? =
        userDao.findByUsername(username)?.toDomain()

    override suspend fun getByRole(role: UserRole): List<User> =
        userDao.getByRole(role.name).map { it.toDomain() }

    override suspend fun insert(user: User, password: String) {
        userDao.insert(user.toEntity(passwordHasher.hash(password)))
    }

    override suspend fun updateName(username: String, name: String) {
        userDao.updateName(username, name)
    }

    override suspend fun updatePassword(username: String, password: String) {
        userDao.updatePassword(username, passwordHasher.hash(password))
    }

    override suspend fun setActive(username: String, active: Boolean) {
        userDao.setActive(username, active)
    }
}
