package org.donnico.projectv1.auth.domain.model

sealed class AuthException(message: String) : Exception(message) {
    class MissingCredentials : AuthException("Ingresa tu usuario y contraseña.")

    class InvalidCredentials : AuthException(
        "Usuario o contraseña incorrectos. Verifica tus credenciales."
    )

    class InactiveAccount : AuthException(
        "Tu cuenta está desactivada. Consulta con el administrador."
    )
}
