package org.donnico.projectv1.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Colores de DonNico por función. Hay una paleta clara y una oscura con los mismos nombres. */
@Immutable
data class DonNicoPalette(
    val brand: Color,
    val action: Color,
    val onAction: Color,
    val background: Color,
    val surface: Color,
    val field: Color,
    val section: Color,
    val border: Color,
    val controlBorder: Color,
    val text: Color,
    val textMuted: Color,
    val disabled: Color,
    val onDisabled: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val drawer: Color,
    val drawerHighlight: Color,
    val onDrawer: Color,
    val onDrawerMuted: Color,
    val drawerDivider: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
)

internal val DonNicoLightPalette = DonNicoPalette(
    brand = Color(0xFFE07A3A),
    action = Color(0xFFA9471B),
    onAction = Color.White,
    background = Color(0xFFF5E6D3),
    surface = Color(0xFFFEFAF5),
    field = Color(0xFFFDF6EE),
    section = Color(0xFFFDF0E0),
    border = Color(0xFFE8D5BC),
    controlBorder = Color(0xFF96785B),
    text = Color(0xFF4A3020),
    textMuted = Color(0xFF725547),
    disabled = Color(0xFFF0D8C0),
    onDisabled = Color(0xFF725547),
    accentContainer = Color(0xFFFDE8D5),
    onAccentContainer = Color(0xFF8D3817),
    drawer = Color(0xFF2C1A0E),
    drawerHighlight = Color(0xFF352011),
    onDrawer = Color(0xFFFDF6EE),
    onDrawerMuted = Color(0xFFBF9A72),
    drawerDivider = Color(0x14FFFFFF),
    successContainer = Color(0xFFE8F5EC),
    onSuccessContainer = Color(0xFF315C3B),
    errorContainer = Color(0xFFFFEDEA),
    onErrorContainer = Color(0xFF962C23),
)

internal val DonNicoDarkPalette = DonNicoPalette(
    brand = Color(0xFFE07A3A),
    action = Color(0xFFE8854A),
    onAction = Color(0xFF1A100A),
    background = Color(0xFF1A100A),
    surface = Color(0xFF26180F),
    field = Color(0xFF2F1F14),
    section = Color(0xFF33221A),
    border = Color(0xFF4A3426),
    controlBorder = Color(0xFF9C7F62),
    text = Color(0xFFF5E6D3),
    textMuted = Color(0xFFCDB08F),
    disabled = Color(0xFF3A2A1F),
    onDisabled = Color(0xFFCDB08F),
    accentContainer = Color(0xFF4A2A14),
    onAccentContainer = Color(0xFFFFC9A3),
    drawer = Color(0xFF120A05),
    drawerHighlight = Color(0xFF22150C),
    onDrawer = Color(0xFFF5E6D3),
    onDrawerMuted = Color(0xFFC9A882),
    drawerDivider = Color(0x14FFFFFF),
    successContainer = Color(0xFF1F3326),
    onSuccessContainer = Color(0xFFA8D8B4),
    errorContainer = Color(0xFF3D1A16),
    onErrorContainer = Color(0xFFFFB4A8),
)

internal val LocalDonNicoPalette = staticCompositionLocalOf { DonNicoLightPalette }
