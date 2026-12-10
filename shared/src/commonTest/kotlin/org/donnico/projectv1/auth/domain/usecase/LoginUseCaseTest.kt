package org.donnico.projectv1.auth.domain.usecase

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.donnico.projectv1.auth.data.datasource.InMemoryUserLocalDataSource
import org.donnico.projectv1.auth.data.repository.AuthRepositoryImpl
import org.donnico.projectv1.auth.domain.model.AuthException
import org.donnico.projectv1.auth.domain.model.UserRole

class LoginUseCaseTest {
    private val dataSource = InMemoryUserLocalDataSource()
    private val repository = AuthRepositoryImpl(dataSource)
    private val login = LoginUseCase(repository)
    private val logout = LogoutUseCase(repository)
    private val observeSession = ObserveSessionUseCase(repository)

    @Test
    fun `admin demo account logs in with admin role`() = runBlocking<Unit> {
        val user = login("admin", "admin123").getOrThrow()

        assertEquals(UserRole.ADMIN, user.role)
        assertTrue(user.isAdmin)
        assertEquals(user, observeSession().value)
    }

    @Test
    fun `employee demo account logs in with employee role`() = runBlocking<Unit> {
        val user = login("maria", "emp123").getOrThrow()

        assertEquals(UserRole.EMPLOYEE, user.role)
        assertEquals("Ana López", user.name)
        assertEquals(UserRole.EMPLOYEE, observeSession().value?.role)
    }

    @Test
    fun `username is trimmed and case insensitive`() = runBlocking<Unit> {
        val result = login("  Admin ", "admin123")

        assertTrue(result.isSuccess)
    }

    @Test
    fun `wrong password fails and keeps session empty`() = runBlocking<Unit> {
        val result = login("admin", "incorrecta")

        assertIs<AuthException.InvalidCredentials>(result.exceptionOrNull())
        assertNull(observeSession().value)
    }

    @Test
    fun `unknown user fails`() = runBlocking<Unit> {
        val result = login("nadie", "admin123")

        assertIs<AuthException.InvalidCredentials>(result.exceptionOrNull())
    }

    @Test
    fun `blank fields fail before checking accounts`() = runBlocking<Unit> {
        val result = login("   ", "")

        assertIs<AuthException.MissingCredentials>(result.exceptionOrNull())
    }

    @Test
    fun `inactive account cannot log in`() = runBlocking<Unit> {
        dataSource.seedIfEmpty()
        dataSource.setActive("juan", false)

        val result = login("juan", "emp123")

        assertIs<AuthException.InactiveAccount>(result.exceptionOrNull())
        assertNull(observeSession().value)
    }

    @Test
    fun `logout clears the active session`() = runBlocking<Unit> {
        login("admin", "admin123").getOrThrow()

        logout()

        assertNull(observeSession().value)
    }
}
