package org.donnico.projectv1.auth.domain.usecase

import org.donnico.projectv1.auth.domain.repository.AdminSetupRepository
import org.donnico.projectv1.auth.domain.repository.AuthRepository

class ConfigureAdminUseCase(
    private val repository: AdminSetupRepository,
    private val authRepository: AuthRepository,
) {
    suspend fun needsSetup(): Boolean = repository.needsSetup()

    suspend operator fun invoke(username: String, password: String, currentPassword: String = ""): Result<Unit> {
        val cleanUsername = username.trim()
        if (cleanUsername.isBlank() || cleanUsername.any { it.isWhitespace() }) {
            return Result.failure(IllegalArgumentException("Ingresa un usuario sin espacios"))
        }
        if (password.length < 7) {
            return Result.failure(IllegalArgumentException("La contraseña debe tener al menos 7 caracteres"))
        }
        val existing = !repository.needsSetup()
        val currentUser = authRepository.currentUser.value
        if (existing && currentUser?.isAdmin != true) {
            return Result.failure(IllegalStateException("Solo el administrador puede cambiar esta cuenta"))
        }
        val result = repository.configure(cleanUsername, password, currentUser?.username, currentPassword)
        if (result.isSuccess && existing) authRepository.logout()
        return result
    }
}
