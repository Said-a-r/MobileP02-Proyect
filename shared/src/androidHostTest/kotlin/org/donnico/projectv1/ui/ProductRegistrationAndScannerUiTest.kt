package org.donnico.projectv1.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import org.donnico.projectv1.designsystem.theme.DonNicoTheme
import org.donnico.projectv1.di.initKoinAndroid
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.donnico.projectv1.product.presentation.screen.ProductRegistrationScreen
import org.donnico.projectv1.scanner.presentation.screen.ProductScannerScreen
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
 * Pruebas UI integradas de registro y consulta manual de productos
 * contra Room y Koin reales.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "es-rBO-w411dp-h2400dp")
class ProductRegistrationAndScannerUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        stopKoin()
        val app = RuntimeEnvironment.getApplication()
        app.deleteDatabase("donnico_room.db")
        initKoinAndroid(app)
    }

    @After
    fun tearDown() {
        runCatching { GlobalContext.getOrNull()?.get<DonNicoRoomDatabase>()?.close() }
        stopKoin()
    }

    @Test
    fun registersNewProductAndRejectsDuplicateBarcode() {
        var shownBarcode: String? = null
        composeRule.setContent {
            DonNicoTheme {
                ProductRegistrationScreen(onShowProduct = { shownBarcode = it })
            }
        }

        // 1. Registrar un producto nuevo por código manual
        composeRule.onNodeWithContentDescription("CÓDIGO DE BARRAS").performTextInput("7799999999991")
        composeRule.onNodeWithText("Continuar").performClick()

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Guardar producto") > 0
        }
        composeRule.onNodeWithContentDescription("NOMBRE *").performTextInput("Zapato formal")
        composeRule.onNodeWithContentDescription("PRECIO DE VENTA (Bs) *").performTextInput("420")
        composeRule.onNodeWithText("Guardar producto").performClick()

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Producto agregado al catálogo") > 0
        }
        composeRule.onNodeWithText("Producto agregado al catálogo").assertIsDisplayed()

        composeRule.onNodeWithText("Mostrar producto").performClick()
        assertEquals("7799999999991", shownBarcode)

        // 2. Intentar registrar el mismo código otra vez -> debe rechazar duplicado
        composeRule.onNodeWithText("Escanear otro código").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Continuar") > 0
        }
        composeRule.onNodeWithContentDescription("CÓDIGO DE BARRAS").performTextInput("7799999999991")
        composeRule.onNodeWithText("Continuar").performClick()

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Guardar producto") > 0
        }
        composeRule.onNodeWithContentDescription("NOMBRE *").performTextInput("Duplicado")
        composeRule.onNodeWithContentDescription("PRECIO DE VENTA (Bs) *").performTextInput("100")
        composeRule.onNodeWithText("Guardar producto").performClick()

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Este código ya está registrado") > 0
        }
        composeRule.onNodeWithText("Este código ya está registrado").assertIsDisplayed()
    }

    @Test
    fun scannerFindsExistingProductAndShowsNotFoundMessage() {
        var shownBarcode: String? = null
        composeRule.setContent {
            DonNicoTheme {
                ProductScannerScreen(onShowProduct = { shownBarcode = it })
            }
        }

        // 1. Consultar un producto demo precargado en Room
        composeRule.onNodeWithContentDescription("CÓDIGO DE BARRAS").performTextInput("7790000000010")
        composeRule.onNodeWithText("Consultar").performClick()

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("PRODUCTO ENCONTRADO") > 0
        }
        composeRule.onNodeWithText("Zapatilla urbana (ejemplo)").assertIsDisplayed()
        composeRule.onNodeWithText("350,00 Bs").assertIsDisplayed()
        composeRule.onNodeWithText("Pares: 12").assertIsDisplayed()

        composeRule.onNodeWithText("Mostrar producto").performClick()
        assertEquals("7790000000010", shownBarcode)

        // 2. Consultar un código que no existe
        composeRule.onNodeWithContentDescription("CÓDIGO DE BARRAS").performTextReplacement("9999999999999")
        composeRule.onNodeWithText("Consultar").performClick()

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("No se encontró el producto") > 0
        }
        composeRule.onNodeWithText("No se encontró el producto").assertIsDisplayed()
    }
}
