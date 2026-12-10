package org.donnico.projectv1.auth.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.donnico.projectv1.auth.data.datasource.UserLocalDataSource
import org.donnico.projectv1.auth.domain.model.AuthException
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.repository.AuthRepository

class AuthRepositoryImpl(private val dataSource: UserLocalDataSource) : AuthRepository {
    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    override suspend fun login(username: String, password: String): Result<User> {
        dataSource.seedIfEmpty()
        val user = dataSource.findByCredentials(username, password)
            ?: return Result.failure(AuthException.InvalidCredentials())
        if (!user.active) {
            return Result.failure(AuthException.InactiveAccount())
        }
        _currentUser.value = user
        return Result.success(user)
    }

    override fun logout() {
        _currentUser.value = null
    }
}
