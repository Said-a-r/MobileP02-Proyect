package org.donnico.projectv1.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertTrue

class DonNicoContrastTest {
    private val palettes = mapOf(
        "clara" to DonNicoLightPalette,
        "oscura" to DonNicoDarkPalette,
    )

    @Test
    fun textAndStatusColorsMeetMinimumContrast() {
        palettes.forEach { (name, colors) ->
            val pairs = listOf(
                colors.onAction to colors.action,
                colors.drawer to colors.brand,
                colors.onDrawer to colors.drawer,
                colors.onDrawerMuted to colors.drawer,
                colors.onDrawerMuted to colors.drawerHighlight,
                colors.text to colors.surface,
                colors.text to colors.background,
                colors.textMuted to colors.background,
                colors.textMuted to colors.field,
                colors.onDisabled to colors.disabled,
                colors.onAccentContainer to colors.accentContainer,
                colors.onSuccessContainer to colors.successContainer,
                colors.onErrorContainer to colors.errorContainer,
            )

            pairs.forEach { (foreground, background) ->
                assertContrast(name, foreground, background, minimum = 4.5)
            }
        }
    }

    @Test
    fun fieldAndSecondaryButtonBordersMeetMinimumContrast() {
        palettes.forEach { (name, colors) ->
            assertContrast(name, colors.controlBorder, colors.field, minimum = 3.0)
            assertContrast(name, colors.controlBorder, colors.background, minimum = 3.0)
            assertContrast(name, colors.controlBorder, colors.surface, minimum = 3.0)
        }
    }

    private fun assertContrast(palette: String, first: Color, second: Color, minimum: Double) {
        val firstLuminance = first.luminance()
        val secondLuminance = second.luminance()
        val ratio = (maxOf(firstLuminance, secondLuminance) + 0.05) /
            (minOf(firstLuminance, secondLuminance) + 0.05)

        assertTrue(
            ratio >= minimum,
            "Paleta $palette: contraste de $first y $second es $ratio, se esperaba al menos $minimum",
        )
    }
}
