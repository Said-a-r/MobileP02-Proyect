package org.donnico.projectv1.exchange.data.security

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** Formato: DNX1, sal de 16 bytes, IV de 12 bytes y contenido AES-GCM. */
class ExchangeCipher {
    private val random = SecureRandom()
    private val magic = byteArrayOf(68, 78, 88, 49)

    fun encrypt(plain: ByteArray, passphrase: String): ByteArray {
        val salt = ByteArray(16).also(random::nextBytes)
        val iv = ByteArray(12).also(random::nextBytes)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key(passphrase, salt), GCMParameterSpec(128, iv))
        return magic + salt + iv + cipher.doFinal(plain)
    }

    fun decrypt(bytes: ByteArray, passphrase: String): ByteArray {
        require(bytes.size in 49..10_000_000 && bytes.copyOfRange(0, 4).contentEquals(magic)) {
            "Archivo de intercambio inválido"
        }
        val salt = bytes.copyOfRange(4, 20)
        val iv = bytes.copyOfRange(20, 32)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(passphrase, salt), GCMParameterSpec(128, iv))
        return try {
            cipher.doFinal(bytes.copyOfRange(32, bytes.size))
        } catch (_: Exception) {
            throw IllegalArgumentException("Clave incorrecta o archivo dañado")
        }
    }

    private fun key(passphrase: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, 210_000, 256)
        return try {
            SecretKeySpec(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded, "AES")
        } finally {
            spec.clearPassword()
        }
    }
}
