package org.donnico.projectv1.exchange.domain.repository

import org.donnico.projectv1.auth.domain.model.User

interface ExchangeRepository {
    suspend fun export(user: User, passphrase: String): ByteArray
    suspend fun import(user: User?, bytes: ByteArray, passphrase: String): Result<Unit>
}
