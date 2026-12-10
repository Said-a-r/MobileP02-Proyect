package org.donnico.projectv1.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.model.UserRole
import org.donnico.projectv1.auth.domain.repository.AuthRepository
import org.donnico.projectv1.auth.domain.usecase.ObserveSessionUseCase
import org.donnico.projectv1.designsystem.theme.DonNicoTheme
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.domain.usecase.ListProductsUseCase
import org.donnico.projectv1.stock.FakeProductRepository
import org.donnico.projectv1.stock.FakeStockRepository
import org.donnico.projectv1.stock.domain.usecase.ObserveStockMovementsUseCase
import org.donnico.projectv1.stock.domain.usecase.RegisterStockEntryUseCase
import org.donnico.projectv1.stock.presentation.screen.StockEntryScreen
import org.donnico.projectv1.stock.presentation.viewmodel.StockViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/** Recorrido completo de la pantalla Entrada de Stock con ViewModel real y repositorios de prueba. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h2400dp")
class StockEntryScreenUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private class FakeAuth(user: User?) : AuthRepository {
        override val currentUser: StateFlow<User?> = MutableStateFlow(user)
        override suspend fun login(username: String, password: String): Result<User> = error("no usado")
        override fun logout() = Unit
    }

    private val nike = Product("p1", "111", "Zapatilla Nike", "", 100.0, 50.0, 10, 2)
    private val products = FakeProductRepository(listOf(nike))
    private val stockRepo = FakeStockRepository(products)

    @Before
    fun setUp() {
        val viewModel = StockViewModel(
            ListProductsUseCase(products),
            RegisterStockEntryUseCase(stockRepo),
            ObserveStockMovementsUseCase(stockRepo),
            ObserveSessionUseCase(FakeAuth(User("maria", "Ana López", UserRole.EMPLOYEE, true, "2026-01-01")))
        )
        composeRule.setContent {
            DonNicoTheme { StockEntryScreen(viewModel = viewModel) }
        }
    }

    @Test
    fun startsWithEmptyHistoryAndDisabledConfirmButton() {
        composeRule.onNodeWithText("Entrada de Stock").assertIsDisplayed()
        composeRule.onNodeWithText("No hay movimientos registrados aún").assertIsDisplayed()
        composeRule.onNodeWithText("Confirmar Entrada de Stock").assertIsNotEnabled()
    }

    @Test
    fun registeringAnEntryUpdatesHistoryAndStock() {
        composeRule.onNodeWithContentDescription("Modelo de calzado").performTextInput("nike")
        composeRule.waitUntil(5_000) { composeRule.onAllNodesWithTextCount("Stock actual: 10 pares") > 0 }
        composeRule.onNodeWithText("Zapatilla Nike").performClick()

        composeRule.onNodeWithText("Stock total actual: 10 pares").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Talle 38").performClick()
        composeRule.onNodeWithContentDescription("Cantidad").performTextInput("5")
        composeRule.onNodeWithText("Stock resultante: 15 pares").assertIsDisplayed()

        composeRule.onNodeWithText("Confirmar Entrada de Stock").assertIsEnabled().performClick()

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Se registraron 5 pares talle 38 (Dama) de \"Zapatilla Nike\"") > 0
        }
        composeRule.waitUntil(5_000) { composeRule.onAllNodesWithTextCount("+5 pares") > 0 }
        composeRule.onNodeWithText("Talle 38").assertIsDisplayed()
        assertEquals(15L, products.items.single().stock)
    }

    @Test
    fun switchingSectionShowsItsOwnSizes() {
        composeRule.onNodeWithContentDescription("Talle 35").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Caballero").performClick()

        composeRule.onNodeWithContentDescription("Talle 46").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithContentDescriptionCount("Talle 35"))
    }
}
