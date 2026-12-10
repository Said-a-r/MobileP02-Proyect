package org.donnico.projectv1.auth.domain.usecase

import org.donnico.projectv1.auth.domain.repository.AuthRepository

class LogoutUseCase(private val repository: AuthRepository) {
    operator fun invoke() {
        repository.logout()
    }
}
