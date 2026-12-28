package org.donnico.projectv1.exchange.domain.usecase

import org.donnico.projectv1.auth.domain.repository.AuthRepository
import org.donnico.projectv1.exchange.domain.repository.ExchangeRepository

class ExchangeFilesUseCase(
    private val repository: ExchangeRepository,
    private val authRepository: AuthRepository,
) {
    suspend fun export(passphrase: String): Result<ByteArray> = runCatching {
        val user = requireNotNull(authRepository.currentUser.value) { "Inicia sesión para exportar" }
        require(passphrase.length >= 8) { "La clave del archivo debe tener al menos 8 caracteres" }
        repository.export(user, passphrase)
    }

    suspend fun import(bytes: ByteArray, passphrase: String): Result<Unit> {
        val user = authRepository.currentUser.value
        if (passphrase.length < 8) return Result.failure(IllegalArgumentException("La clave debe tener al menos 8 caracteres"))
        val result = repository.import(user, bytes, passphrase)
        if (result.isSuccess && user?.isAdmin == false) authRepository.logout()
        return result
    }
}
