package org.donnico.projectv1.employees.domain.usecase

import org.donnico.projectv1.auth.domain.repository.AuthRepository
import org.donnico.projectv1.employees.domain.repository.EmployeeRepository

class SetEmployeeActiveUseCase(
    private val authRepository: AuthRepository,
    private val repository: EmployeeRepository
) {
    suspend operator fun invoke(username: String, active: Boolean): Result<Unit> = runCatching {
        authRepository.requireAdmin()
        repository.setActive(username, active)
    }
}
