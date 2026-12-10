package org.donnico.projectv1.auth.domain.repository

import kotlinx.coroutines.flow.StateFlow
import org.donnico.projectv1.auth.domain.model.User

interface AuthRepository {
    val currentUser: StateFlow<User?>

    suspend fun login(username: String, password: String): Result<User>

    fun logout()
}
