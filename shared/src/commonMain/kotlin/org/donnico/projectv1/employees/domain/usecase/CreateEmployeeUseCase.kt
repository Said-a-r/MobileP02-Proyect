package org.donnico.projectv1.employees.domain.usecase

import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.repository.AuthRepository
import org.donnico.projectv1.employees.domain.model.EmployeeRules
import org.donnico.projectv1.employees.domain.repository.EmployeeRepository

class CreateEmployeeUseCase(
    private val authRepository: AuthRepository,
    private val repository: EmployeeRepository
) {
    suspend operator fun invoke(name: String, username: String, password: String): Result<User> = runCatching {
        authRepository.requireAdmin()
        val cleanName = name.trim()
        val cleanUsername = username.trim().lowercase()
        EmployeeRules.validateName(cleanName)
        EmployeeRules.validateUsername(cleanUsername)
        EmployeeRules.validatePassword(password)
        require(!repository.exists(cleanUsername)) { "El usuario \"$cleanUsername\" ya está registrado" }
        repository.create(cleanName, cleanUsername, password)
    }
}
