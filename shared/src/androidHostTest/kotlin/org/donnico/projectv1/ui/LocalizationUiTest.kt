package org.donnico.projectv1.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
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

/** Comprueba que el idioma del sistema se aplica al login, menú, catálogo y stock. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en-rUS-w411dp-h2400dp")
class LocalizationUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        stopKoin()
        val app = RuntimeEnvironment.getApplication()
        app.deleteDatabase("donnico_room.db")
        initKoinAndroid(app)
        seedTestUsers()
    }

    @After
    fun tearDown() {
        runCatching { GlobalContext.getOrNull()?.get<DonNicoRoomDatabase>()?.close() }
        stopKoin()
    }

    @Test
    fun systemEnglishIsUsedThroughNavigationAndLanguageCanBeSelectedAfterLogin() {
        var selectedLanguage: String? = null
        composeRule.setContent { App(onLanguageSelected = { selectedLanguage = it }) }

        composeRule.onNodeWithContentDescription("USERNAME").performTextInput("admin")
        composeRule.onNodeWithContentDescription("PASSWORD").performTextInput("admin123")
        composeRule.onNodeWithText("Sign in").performClick()
        composeRule.waitUntil(10_000) {
            GlobalContext.get().get<AuthRepository>().currentUser.value?.username == "admin"
        }

        composeRule.onNodeWithContentDescription("Open navigation menu").performClick()
        composeRule.onAllNodesWithText("Product scanner").onFirst().assertIsDisplayed()
        composeRule.onNodeWithText("Product management").assertIsDisplayed()
        composeRule.onNodeWithText("Stock entry").assertIsDisplayed()
        composeRule.onNodeWithText("New sale").assertIsDisplayed()
        composeRule.onNodeWithText("Español").performClick()
        assertEquals("es", selectedLanguage)

        composeRule.onNodeWithText("Product management").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTextCount("Registered models: 3") > 0
        }
        composeRule.onNodeWithText("Registered models: 3").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Open navigation menu").performClick()
        composeRule.onNodeWithText("Stock entry").performClick()
        composeRule.onNodeWithText("Record incoming footwear").assertIsDisplayed()
    }
}
