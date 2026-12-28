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
    brand = Color(0xFF00ADAE),
    action = Color(0xFF002C7A),
    onAction = Color.White,
    background = Color(0xFFF2F7FA),
    surface = Color.White,
    field = Color(0xFFF6FAFD),
    section = Color(0xFFE8F3F7),
    border = Color(0xFFC9DDE8),
    controlBorder = Color(0xFF52738C),
    text = Color(0xFF10233E),
    textMuted = Color(0xFF475D71),
    disabled = Color(0xFFDCE5EB),
    onDisabled = Color(0xFF526475),
    accentContainer = Color(0xFFFBE2F0),
    onAccentContainer = Color(0xFF8C004D),
    drawer = Color(0xFF001B4D),
    drawerHighlight = Color(0xFF003477),
    onDrawer = Color.White,
    onDrawerMuted = Color(0xFFB6DBE7),
    drawerDivider = Color(0x14FFFFFF),
    successContainer = Color(0xFFE5F4DB),
    onSuccessContainer = Color(0xFF286000),
    errorContainer = Color(0xFFFDE7F2),
    onErrorContainer = Color(0xFF9A0056),
)

internal val DonNicoDarkPalette = DonNicoPalette(
    brand = Color(0xFF00ADAE),
    action = Color(0xFF68D4D4),
    onAction = Color(0xFF001B27),
    background = Color(0xFF070F1E),
    surface = Color(0xFF101D33),
    field = Color(0xFF172842),
    section = Color(0xFF182D4B),
    border = Color(0xFF2B4462),
    controlBorder = Color(0xFF92B8D0),
    text = Color(0xFFF4F8FC),
    textMuted = Color(0xFFB6C7D8),
    disabled = Color(0xFF263A52),
    onDisabled = Color(0xFFB6C7D8),
    accentContainer = Color(0xFF471334),
    onAccentContainer = Color(0xFFFFB7DD),
    drawer = Color(0xFF00132F),
    drawerHighlight = Color(0xFF003477),
    onDrawer = Color.White,
    onDrawerMuted = Color(0xFFB6DBE7),
    drawerDivider = Color(0x14FFFFFF),
    successContainer = Color(0xFF183513),
    onSuccessContainer = Color(0xFFB7EF8A),
    errorContainer = Color(0xFF40132B),
    onErrorContainer = Color(0xFFFFB4D4),
)

internal val LocalDonNicoPalette = staticCompositionLocalOf { DonNicoLightPalette }
