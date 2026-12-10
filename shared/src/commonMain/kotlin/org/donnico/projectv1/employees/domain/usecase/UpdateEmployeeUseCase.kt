package org.donnico.projectv1.employees.domain.usecase

import org.donnico.projectv1.auth.domain.repository.AuthRepository
import org.donnico.projectv1.employees.domain.model.EmployeeRules
import org.donnico.projectv1.employees.domain.repository.EmployeeRepository

/**
 * El nombre de usuario no se edita: las ventas guardan el usuario del vendedor.
 * La contraseña solo cambia si se escribe una nueva.
 */
class UpdateEmployeeUseCase(
    private val authRepository: AuthRepository,
    private val repository: EmployeeRepository
) {
    suspend operator fun invoke(username: String, name: String, newPassword: String): Result<Unit> = runCatching {
        authRepository.requireAdmin()
        val cleanName = name.trim()
        EmployeeRules.validateName(cleanName)
        if (newPassword.isNotEmpty()) EmployeeRules.validatePassword(newPassword)
        repository.updateName(username, cleanName)
        if (newPassword.isNotEmpty()) repository.updatePassword(username, newPassword)
    }
}
