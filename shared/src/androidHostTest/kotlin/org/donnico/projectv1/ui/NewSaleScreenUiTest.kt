package org.donnico.projectv1.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import kotlinx.coroutines.runBlocking
import org.donnico.projectv1.auth.domain.repository.AuthRepository
import org.donnico.projectv1.designsystem.theme.DonNicoTheme
import org.donnico.projectv1.di.initKoinAndroid
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.donnico.projectv1.product.domain.model.ProductSearchResult
import org.donnico.projectv1.product.domain.usecase.FindProductByBarcodeUseCase
import org.donnico.projectv1.sales.presentation.screen.NewSaleScreen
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
 * Pruebas UI integradas de Nueva venta con Koin y Room reales:
 * carrito, descuento, cobro con actualización de stock y control de stock insuficiente.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "es-rBO-w411dp-h2400dp")
class NewSaleScreenUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        stopKoin()
        val app = RuntimeEnvironment.getApplication()
        app.deleteDatabase("donnico_room.db")
        initKoinAndroid(app)
        seedTestUsers()
        runBlocking {
            GlobalContext.get().get<AuthRepository>().login("maria", "emp123")
        }
        composeRule.setContent {
            DonNicoTheme {
                NewSaleScreen()
            }
        }
    }

    @After
    fun tearDown() {
        runCatching { GlobalContext.getOrNull()?.get<DonNicoRoomDatabase>()?.close() }
        stopKoin()
    }

    @Test
    fun completesSaleWithDiscountAndReducesStockInRoom() {
        composeRule.onNodeWithText("Nueva venta").assertIsDisplayed()
        composeRule.onNodeWithText("Cobrar").assertIsNotEnabled()

        // Buscar Zapatilla urbana (ejemplo) (Bs 350, stock inicial 12) y agregar 2 pares
        composeRule.onAllNodes(hasSetTextAction())[0].performTextInput("Zapatilla")
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Zapatilla urbana (ejemplo)") > 0
        }
        composeRule.onNodeWithText("Zapatilla urbana (ejemplo)").performClick()
        composeRule.onNodeWithText("+").performClick()

        // Aplicar 10% de descuento sobre Bs 700 -> total Bs 630,00
        composeRule.onNodeWithText("Porcentaje").performClick()
        composeRule.onAllNodes(hasSetTextAction())[1].performTextInput("10")

        composeRule.onNodeWithText("Descuento aplicado").assertIsDisplayed()
        composeRule.onNodeWithText("- 70,00 Bs").assertIsDisplayed()
        composeRule.onNodeWithText("Cobrar 630,00 Bs").assertIsEnabled().performClick()

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Venta registrada • 630,00 Bs") > 0
        }
        composeRule.onNodeWithText("Venta registrada • 630,00 Bs").assertIsDisplayed()

        // Comprobar que el stock real en Room bajó de 12 a 10
        val findProduct = GlobalContext.get().get<FindProductByBarcodeUseCase>()
        val result = runBlocking { findProduct("7790000000010") }
        val updatedProduct = (result as ProductSearchResult.Found).product
        assertEquals(10L, updatedProduct.stock)
    }

    @Test
    fun showsInsufficientStockErrorAndCancelClearsCart() {
        // Bota caballero (ejemplo) tiene stock inicial 5 en la base demo
        composeRule.onAllNodes(hasSetTextAction())[0].performTextInput("Bota")
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Bota caballero (ejemplo)") > 0
        }
        composeRule.onNodeWithText("Bota caballero (ejemplo)").performClick()

        // Subir hasta 5 y luego intentar uno más (6 > 5)
        repeat(5) {
            composeRule.onNodeWithText("+").performClick()
        }

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Stock insuficiente para Bota caballero (ejemplo) (disponible: 5)") > 0
        }
        composeRule.onNodeWithText("Stock insuficiente para Bota caballero (ejemplo) (disponible: 5)").assertIsDisplayed()

        // Cancelar venta limpia el carrito y vuelve a deshabilitar Cobrar
        composeRule.onNodeWithText("Cancelar venta").performClick()
        composeRule.onNodeWithText("Cobrar").assertIsNotEnabled()
    }
}
