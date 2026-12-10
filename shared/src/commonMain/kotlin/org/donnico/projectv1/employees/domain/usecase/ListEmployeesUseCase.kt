package org.donnico.projectv1.employees.domain.usecase

import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.repository.AuthRepository
import org.donnico.projectv1.employees.domain.repository.EmployeeRepository

class ListEmployeesUseCase(
    private val authRepository: AuthRepository,
    private val repository: EmployeeRepository
) {
    suspend operator fun invoke(): Result<List<User>> = runCatching {
        authRepository.requireAdmin()
        repository.getAll()
    }
}
