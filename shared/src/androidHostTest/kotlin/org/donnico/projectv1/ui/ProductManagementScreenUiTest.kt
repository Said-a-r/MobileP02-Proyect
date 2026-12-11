package org.donnico.projectv1.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import org.donnico.projectv1.designsystem.theme.DonNicoTheme
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.domain.usecase.ListProductsUseCase
import org.donnico.projectv1.product.presentation.screen.ProductManagementScreen
import org.donnico.projectv1.product.presentation.viewmodel.ProductManagementViewModel
import org.donnico.projectv1.stock.FakeProductRepository
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

/** Pruebas de UI Compose de la pantalla de gestión de productos con un repositorio de prueba. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "es-rBO-w411dp-h2400dp")
class ProductManagementScreenUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val products = listOf(
        Product("p1", "7790000000010", "Zapatilla urbana", "Uso diario", 350.0, 190.0, 12, 3),
        Product("p2", "7790000000027", "Sandalia dama", "Verano", 220.0, 115.0, 0, 3),
        Product("p3", "7790000000034", "Bota caballero", "Cuero", 480.0, 265.0, 5, 2),
    )

    @Before
    fun setUp() {
        val repository = FakeProductRepository(products)
        val viewModel = ProductManagementViewModel(ListProductsUseCase(repository), repository)
        composeRule.setContent {
            DonNicoTheme {
                ProductManagementScreen(initialSearch = "", viewModel = viewModel)
            }
        }
        composeRule.waitUntil(5_000) { composeRule.onAllNodesWithTextCount("Zapatilla urbana") > 0 }
    }

    @Test
    fun listsAllProductsWithCountAndStock() {
        composeRule.onNodeWithText("Gestión de productos").assertIsDisplayed()
        composeRule.onNodeWithText("Modelos registrados: 3").assertIsDisplayed()
        composeRule.onNodeWithText("Zapatilla urbana").assertIsDisplayed()
        composeRule.onNodeWithText("Sandalia dama").assertIsDisplayed()
        composeRule.onNodeWithText("Bota caballero").assertIsDisplayed()
        composeRule.onNodeWithText("Pares: 12").assertIsDisplayed()
    }

    @Test
    fun searchByNameFiltersTheList() {
        composeRule.onNodeWithContentDescription("Buscar producto").performTextInput("bota")

        composeRule.onNodeWithText("Bota caballero").assertIsDisplayed()
        composeRule.waitUntil(5_000) { composeRule.onAllNodesWithTextCount("Zapatilla urbana") == 0 }
        check(composeRule.onAllNodesWithTextCount("Sandalia dama") == 0)
    }

    @Test
    fun searchByBarcodeFindsTheProduct() {
        composeRule.onNodeWithContentDescription("Buscar producto").performTextInput("7790000000027")

        composeRule.onNodeWithText("Sandalia dama").assertIsDisplayed()
        composeRule.waitUntil(5_000) { composeRule.onAllNodesWithTextCount("Bota caballero") == 0 }
    }

    @Test
    fun searchWithoutMatchesShowsEmptyState() {
        composeRule.onNodeWithContentDescription("Buscar producto").performTextInput("inexistente")

        composeRule.onNodeWithText("No se encontraron productos").assertIsDisplayed()
    }
}
