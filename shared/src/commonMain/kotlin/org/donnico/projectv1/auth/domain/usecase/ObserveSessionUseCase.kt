package org.donnico.projectv1.auth.domain.usecase

import kotlinx.coroutines.flow.StateFlow
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.repository.AuthRepository

class ObserveSessionUseCase(private val repository: AuthRepository) {
    operator fun invoke(): StateFlow<User?> = repository.currentUser
}
