package org.donnico.projectv1.auth.data.datasource

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class PasswordHasher {
    private val random = SecureRandom()

    fun hash(password: String): String {
        val salt = ByteArray(16).also(random::nextBytes)
        val iterations = 210_000
        return "pbkdf2:$iterations:${salt.toHex()}:${derive(password, salt, iterations).toHex()}"
    }

    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split(':')
        if (parts.size != 4 || parts[0] != "pbkdf2") {
            if (stored.startsWith("pbkdf2")) return false
            // Las cuentas de instalaciones anteriores se actualizan al entrar correctamente.
            return MessageDigest.isEqual(password.toByteArray(), stored.toByteArray())
        }
        val iterations = parts[1].toIntOrNull() ?: return false
        if (iterations < 100_000) return false
        val salt = parts[2].fromHex() ?: return false
        val expected = parts[3].fromHex() ?: return false
        return MessageDigest.isEqual(derive(password, salt, iterations), expected)
    }

    fun isHashed(stored: String): Boolean = stored.startsWith("pbkdf2:")

    private fun derive(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.fromHex(): ByteArray? = runCatching {
        require(length % 2 == 0)
        chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }.getOrNull()
}
