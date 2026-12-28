package org.donnico.projectv1.auth.domain.repository

interface AdminSetupRepository {
    suspend fun needsSetup(): Boolean
    suspend fun configure(username: String, password: String, currentUsername: String?, currentPassword: String): Result<Unit>
}
