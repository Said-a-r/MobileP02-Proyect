package org.donnico.projectv1.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.donnico.projectv1.auth.data.datasource.InMemoryUserLocalDataSource
import org.donnico.projectv1.auth.data.repository.AuthRepositoryImpl
import org.donnico.projectv1.auth.domain.model.UserRole
import org.donnico.projectv1.auth.domain.usecase.LoginUseCase
import org.donnico.projectv1.auth.presentation.screen.LoginScreen
import org.donnico.projectv1.auth.presentation.viewmodel.LoginViewModel
import org.donnico.projectv1.designsystem.theme.DonNicoTheme
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Pruebas de UI Compose del login con el ViewModel y el repositorio reales (cuentas demo en memoria). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "es-rBO-w411dp-h2400dp")
class LoginScreenUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var repository: AuthRepositoryImpl

    @Before
    fun setUp() {
        repository = AuthRepositoryImpl(InMemoryUserLocalDataSource())
        composeRule.setContent {
            DonNicoTheme {
                LoginScreen(viewModel = LoginViewModel(LoginUseCase(repository)))
            }
        }
    }

    private fun typeCredentials(username: String, password: String) {
        if (username.isNotEmpty()) composeRule.onNodeWithContentDescription("NOMBRE DE USUARIO").performTextInput(username)
        if (password.isNotEmpty()) composeRule.onNodeWithContentDescription("CONTRASEÑA").performTextInput(password)
    }

    private fun submit() {
        composeRule.onNodeWithText("Ingresar al sistema").performClick()
    }

    @Test
    fun showsFormAndDemoAccounts() {
        composeRule.onNodeWithText("Comercial Don Nico").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("NOMBRE DE USUARIO").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("CONTRASEÑA").assertIsDisplayed()
        composeRule.onNodeWithText("Ingresar al sistema").assertIsDisplayed()
        composeRule.onNodeWithText("admin / admin123").assertIsDisplayed()
        composeRule.onNodeWithText("maria / emp123").assertIsDisplayed()
    }

    @Test
    fun emptyFieldsShowMissingCredentialsError() {
        submit()

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Ingresa tu usuario y contraseña.") > 0
        }
        composeRule.onNodeWithText("Ingresa tu usuario y contraseña.").assertIsDisplayed()
        assertNull(repository.currentUser.value)
    }

    @Test
    fun wrongPasswordShowsErrorAndKeepsSessionEmpty() {
        typeCredentials("admin", "incorrecta")
        submit()

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Usuario o contraseña incorrectos. Verifica tus credenciales.") > 0
        }
        assertNull(repository.currentUser.value)
    }

    @Test
    fun validAdminCredentialsStartAdminSession() {
        typeCredentials("admin", "admin123")
        submit()

        composeRule.waitUntil(5_000) { repository.currentUser.value != null }
        assertEquals("admin", repository.currentUser.value?.username)
        assertEquals(UserRole.ADMIN, repository.currentUser.value?.role)
    }

    @Test
    fun tappingDemoAccountFillsCredentialsAndLogsInAsEmployee() {
        composeRule.onNodeWithText("Empleado").performClick()
        submit()

        composeRule.waitUntil(5_000) { repository.currentUser.value != null }
        assertEquals("maria", repository.currentUser.value?.username)
        assertEquals(UserRole.EMPLOYEE, repository.currentUser.value?.role)
    }
}
