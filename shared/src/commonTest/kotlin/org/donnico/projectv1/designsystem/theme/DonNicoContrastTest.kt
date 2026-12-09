package org.donnico.projectv1.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertTrue

class DonNicoContrastTest {
    @Test
    fun textAndStatusColorsMeetMinimumContrast() {
        val colors = DonNicoColors
        val pairs = listOf(
            colors.OnAction to colors.Action,
            colors.Drawer to colors.Brand,
            colors.OnDrawer to colors.Drawer,
            colors.OnDrawerMuted to colors.Drawer,
            colors.OnDrawerMuted to colors.DrawerHighlight,
            colors.Text to colors.Surface,
            colors.TextMuted to colors.Background,
            colors.TextMuted to colors.Field,
            colors.OnDisabled to colors.Disabled,
            colors.OnAccentContainer to colors.AccentContainer,
            colors.OnSuccessContainer to colors.SuccessContainer,
            colors.OnErrorContainer to colors.ErrorContainer,
        )

        pairs.forEach { (foreground, background) ->
            assertContrast(foreground, background, minimum = 4.5)
        }
    }

    @Test
    fun fieldAndSecondaryButtonBordersMeetMinimumContrast() {
        val colors = DonNicoColors
        assertContrast(colors.ControlBorder, colors.Field, minimum = 3.0)
        assertContrast(colors.ControlBorder, colors.Background, minimum = 3.0)
        assertContrast(colors.ControlBorder, colors.Surface, minimum = 3.0)
    }

    private fun assertContrast(first: Color, second: Color, minimum: Double) {
        val firstLuminance = first.luminance()
        val secondLuminance = second.luminance()
        val ratio = (maxOf(firstLuminance, secondLuminance) + 0.05) /
            (minOf(firstLuminance, secondLuminance) + 0.05)

        assertTrue(ratio >= minimum, "Contrast of $first and $second is $ratio, expected at least $minimum")
    }
}
