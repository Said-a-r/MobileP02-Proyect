package org.donnico.projectv1.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.donnico.projectv1.App
import org.donnico.projectv1.auth.domain.repository.AuthRepository
import org.donnico.projectv1.di.initKoinAndroid
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.koin.core.context.stopKoin
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Pruebas UI integradas del arranque completo con Koin real:
 * login por rol, opciones visibles del menú lateral, navegación entre módulos y cierre de sesión.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "es-rBO-w411dp-h2400dp")
class AppNavigationUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        stopKoin()
        val app = RuntimeEnvironment.getApplication()
        app.deleteDatabase("donnico_room.db")
        initKoinAndroid(app)
        seedTestUsers()
        composeRule.setContent {
            App()
        }
    }

    @After
    fun tearDown() {
        runCatching { GlobalContext.getOrNull()?.get<DonNicoRoomDatabase>()?.close() }
        stopKoin()
    }

    private fun loginAs(username: String, password: String) {
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Ingresar al sistema") > 0
        }
        composeRule.onNodeWithContentDescription("NOMBRE DE USUARIO").performTextInput(username)
        composeRule.onNodeWithContentDescription("CONTRASEÑA").performTextInput(password)
        composeRule.onNodeWithText("Ingresar al sistema").performClick()
        composeRule.waitUntil(10_000) {
            GlobalContext.get().get<AuthRepository>().currentUser.value?.username == username
        }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithContentDescriptionCount("Abrir menú de navegación") > 0
        }
    }

    private fun openDrawer() {
        composeRule.onNodeWithContentDescription("Abrir menú de navegación").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun adminSeesAllSectionsCanNavigateAndLogout() {
        loginAs("admin", "admin123")
        openDrawer()

        composeRule.onNodeWithText("Nueva venta").assertIsDisplayed()
        composeRule.onAllNodesWithText("Panel de control").onFirst().assertIsDisplayed()
        composeRule.onAllNodesWithText("Reporte de ventas").onFirst().assertIsDisplayed()
        composeRule.onNodeWithText("Gestión de productos").assertIsDisplayed()
        composeRule.onAllNodesWithText("Escáner de productos").onFirst().assertIsDisplayed()
        composeRule.onNodeWithText("Agregar producto con escáner").assertIsDisplayed()
        composeRule.onNodeWithText("Entrada de stock").assertIsDisplayed()
        composeRule.onNodeWithText("Gestión de vendedores").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTextCount("Mis ventas"))

        // Verifica que Koin resuelve pantallas integradas al navegar desde el menú
        composeRule.onNodeWithText("Nueva venta").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("BUSCAR CALZADO") > 0
        }
        composeRule.onNodeWithText("BUSCAR CALZADO").assertIsDisplayed()

        openDrawer()
        composeRule.onNodeWithText("Entrada de stock").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTextCount("Confirmar entrada de stock") > 0
        }

        openDrawer()
        composeRule.onNodeWithText("Cerrar sesión").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Ingresar al sistema") > 0
        }
        composeRule.onNodeWithText("Ingresar al sistema").assertIsDisplayed()
    }

    @Test
    fun employeeOnlySeesAllowedSectionsAndCanLogout() {
        loginAs("maria", "emp123")
        openDrawer()

        composeRule.onAllNodesWithText("Nueva venta").onFirst().assertIsDisplayed()
        composeRule.onAllNodesWithText("Panel de control").onFirst().assertIsDisplayed()
        composeRule.onAllNodesWithText("Mis ventas").onFirst().assertIsDisplayed()
        composeRule.onAllNodesWithText("Escáner de productos").onFirst().assertIsDisplayed()
        composeRule.onAllNodesWithText("Entrada de stock").onFirst().assertIsDisplayed()

        assertEquals(0, composeRule.onAllNodesWithTextCount("Gestión de productos"))
        assertEquals(0, composeRule.onAllNodesWithTextCount("Agregar producto con escáner"))
        assertEquals(0, composeRule.onAllNodesWithTextCount("Gestión de vendedores"))
        assertEquals(0, composeRule.onAllNodesWithTextCount("Reporte de ventas"))

        composeRule.onNodeWithText("Cerrar sesión").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Ingresar al sistema") > 0
        }
        composeRule.onNodeWithText("Ingresar al sistema").assertIsDisplayed()
    }
}
