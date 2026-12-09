package org.donnico.projectv1.employees.domain.usecase

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import org.donnico.projectv1.auth.data.datasource.InMemoryUserLocalDataSource
import org.donnico.projectv1.auth.data.repository.AuthRepositoryImpl
import org.donnico.projectv1.auth.domain.model.AuthException
import org.donnico.projectv1.auth.domain.model.UserRole
import org.donnico.projectv1.auth.domain.usecase.LoginUseCase
import org.donnico.projectv1.auth.domain.usecase.LogoutUseCase
import org.donnico.projectv1.employees.data.repository.EmployeeRepositoryImpl
import org.donnico.projectv1.employees.domain.model.EmployeeRules

class EmployeeManagementTest {
    // Login y empleados comparten la misma fuente, como en la app.
    private val dataSource = InMemoryUserLocalDataSource()
    private val authRepository = AuthRepositoryImpl(dataSource)
    private val employeeRepository = EmployeeRepositoryImpl(dataSource) { "2026-12-09" }

    private val login = LoginUseCase(authRepository)
    private val logout = LogoutUseCase(authRepository)
    private val listEmployees = ListEmployeesUseCase(authRepository, employeeRepository)
    private val createEmployee = CreateEmployeeUseCase(authRepository, employeeRepository)
    private val updateEmployee = UpdateEmployeeUseCase(authRepository, employeeRepository)
    private val setEmployeeActive = SetEmployeeActiveUseCase(authRepository, employeeRepository)

    private suspend fun loginAsAdmin() = login("admin", "admin123").getOrThrow()

    @Test
    fun `created employee can log in with its credentials`() = runBlocking<Unit> {
        loginAsAdmin()
        val created = createEmployee(" Carla Rojas ", " Carla ", "clave123").getOrThrow()
        logout()

        val user = login("carla", "clave123").getOrThrow()

        assertEquals("carla", created.username)
        assertEquals("2026-12-09", created.createdAt)
        assertEquals("Carla Rojas", user.name)
        assertEquals(UserRole.EMPLOYEE, user.role)
    }

    @Test
    fun `list shows only employees`() = runBlocking<Unit> {
        loginAsAdmin()

        val employees = listEmployees().getOrThrow()

        assertEquals(listOf("Ana López", "Juan Pérez"), employees.map { it.name })
    }

    @Test
    fun `duplicate username is rejected`() = runBlocking<Unit> {
        loginAsAdmin()

        val result = createEmployee("Otra María", "maria", "clave123")

        assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("ya está registrado"))
    }

    @Test
    fun `invalid data is rejected`() = runBlocking<Unit> {
        loginAsAdmin()

        assertTrue(createEmployee("Carla", "carla", "123").isFailure)
        assertTrue(createEmployee("   ", "carla", "clave123").isFailure)
        assertTrue(createEmployee("Carla", "carla rojas", "clave123").isFailure)
        assertEquals(2, listEmployees().getOrThrow().size)
    }

    @Test
    fun `employee session cannot manage employees`() = runBlocking<Unit> {
        login("maria", "emp123").getOrThrow()

        val list = listEmployees()
        val create = createEmployee("Carla", "carla", "clave123")
        val deactivate = setEmployeeActive("juan", false)

        assertEquals(EmployeeRules.ADMIN_ONLY_MESSAGE, list.exceptionOrNull()?.message)
        assertTrue(create.isFailure)
        assertTrue(deactivate.isFailure)
    }

    @Test
    fun `deactivated employee cannot log in until reactivated`() = runBlocking<Unit> {
        loginAsAdmin()
        setEmployeeActive("juan", false).getOrThrow()
        assertFalse(listEmployees().getOrThrow().first { it.username == "juan" }.active)

        assertIs<AuthException.InactiveAccount>(login("juan", "emp123").exceptionOrNull())

        loginAsAdmin()
        setEmployeeActive("juan", true).getOrThrow()
        assertTrue(login("juan", "emp123").isSuccess)
    }

    @Test
    fun `editing changes name and password only when given`() = runBlocking<Unit> {
        loginAsAdmin()
        updateEmployee("juan", "Juan P. Rojas", "").getOrThrow()
        assertTrue(login("juan", "emp123").isSuccess)

        loginAsAdmin()
        updateEmployee("juan", "Juan P. Rojas", "nueva123").getOrThrow()

        assertIs<AuthException.InvalidCredentials>(login("juan", "emp123").exceptionOrNull())
        assertEquals("Juan P. Rojas", login("juan", "nueva123").getOrThrow().name)
    }
}
