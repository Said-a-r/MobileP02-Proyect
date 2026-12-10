package org.donnico.projectv1.auth.domain.usecase

import org.donnico.projectv1.auth.domain.model.AuthException
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.repository.AuthRepository

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String): Result<User> {
        val cleanUsername = username.trim().lowercase()
        if (cleanUsername.isEmpty() || password.isEmpty()) {
            return Result.failure(AuthException.MissingCredentials())
        }
        return repository.login(cleanUsername, password)
    }
}
