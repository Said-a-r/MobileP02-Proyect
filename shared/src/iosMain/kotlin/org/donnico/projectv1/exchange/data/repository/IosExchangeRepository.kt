package org.donnico.projectv1.exchange.data.repository

import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.exchange.domain.repository.ExchangeRepository

class IosExchangeRepository : ExchangeRepository {
    override suspend fun export(user: User, passphrase: String): ByteArray =
        error("El intercambio de archivos requiere la base local Android")

    override suspend fun import(user: User?, bytes: ByteArray, passphrase: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("El intercambio de archivos requiere la base local Android"))
}
