package org.donnico.projectv1.auth.data.datasource

import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.model.UserRole

/**
 * Cuentas en memoria para iOS, donde el proyecto todavía no tiene Room.
 * También sirve en las pruebas comunes.
 */
class InMemoryUserLocalDataSource(private val seedDemos: Boolean = true) : UserLocalDataSource {
    private val accounts = mutableMapOf<String, StoredAccount>()

    override suspend fun seedIfEmpty() {
        if (!seedDemos) return
        if (accounts.isNotEmpty()) return
        DemoAccounts.all.forEach { accounts[it.user.username] = it }
    }

    override suspend fun findByCredentials(username: String, password: String): User? =
        accounts[username]?.takeIf { it.password == password }?.user

    override suspend fun findByUsername(username: String): User? = accounts[username]?.user

    override suspend fun getByRole(role: UserRole): List<User> =
        accounts.values.map { it.user }.filter { it.role == role }.sortedBy { it.name.lowercase() }

    override suspend fun insert(user: User, password: String) {
        check(user.username !in accounts) { "El usuario ${user.username} ya existe" }
        accounts[user.username] = StoredAccount(user, password)
    }

    override suspend fun updateName(username: String, name: String) {
        update(username) { it.copy(user = it.user.copy(name = name)) }
    }

    override suspend fun updatePassword(username: String, password: String) {
        update(username) { it.copy(password = password) }
    }

    override suspend fun setActive(username: String, active: Boolean) {
        update(username) { it.copy(user = it.user.copy(active = active)) }
    }

    fun replaceAdmin(oldUsername: String, newUsername: String, password: String) {
        val old = accounts.remove(oldUsername) ?: error("Administrador no encontrado")
        accounts[newUsername] = old.copy(user = old.user.copy(username = newUsername, name = newUsername), password = password)
    }

    private fun update(username: String, change: (StoredAccount) -> StoredAccount) {
        accounts[username]?.let { accounts[username] = change(it) }
    }
}
