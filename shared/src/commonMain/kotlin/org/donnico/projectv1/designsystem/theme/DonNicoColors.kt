package org.donnico.projectv1.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

/**
 * Colores de la paleta activa (clara u oscura) que instala [DonNicoTheme].
 * Se usan igual que antes, por ejemplo `DonNicoColors.Text`, desde funciones @Composable.
 */
object DonNicoColors {
    private val palette: DonNicoPalette
        @Composable @ReadOnlyComposable get() = LocalDonNicoPalette.current

    val Brand: Color @Composable @ReadOnlyComposable get() = palette.brand
    val Action: Color @Composable @ReadOnlyComposable get() = palette.action
    val OnAction: Color @Composable @ReadOnlyComposable get() = palette.onAction
    val Background: Color @Composable @ReadOnlyComposable get() = palette.background
    val Surface: Color @Composable @ReadOnlyComposable get() = palette.surface
    val Field: Color @Composable @ReadOnlyComposable get() = palette.field
    val Section: Color @Composable @ReadOnlyComposable get() = palette.section
    val Border: Color @Composable @ReadOnlyComposable get() = palette.border
    val ControlBorder: Color @Composable @ReadOnlyComposable get() = palette.controlBorder
    val Text: Color @Composable @ReadOnlyComposable get() = palette.text
    val TextMuted: Color @Composable @ReadOnlyComposable get() = palette.textMuted
    val Disabled: Color @Composable @ReadOnlyComposable get() = palette.disabled
    val OnDisabled: Color @Composable @ReadOnlyComposable get() = palette.onDisabled
    val AccentContainer: Color @Composable @ReadOnlyComposable get() = palette.accentContainer
    val OnAccentContainer: Color @Composable @ReadOnlyComposable get() = palette.onAccentContainer
    val Drawer: Color @Composable @ReadOnlyComposable get() = palette.drawer
    val DrawerHighlight: Color @Composable @ReadOnlyComposable get() = palette.drawerHighlight
    val OnDrawer: Color @Composable @ReadOnlyComposable get() = palette.onDrawer
    val OnDrawerMuted: Color @Composable @ReadOnlyComposable get() = palette.onDrawerMuted
    val DrawerDivider: Color @Composable @ReadOnlyComposable get() = palette.drawerDivider
    val SuccessContainer: Color @Composable @ReadOnlyComposable get() = palette.successContainer
    val OnSuccessContainer: Color @Composable @ReadOnlyComposable get() = palette.onSuccessContainer
    val ErrorContainer: Color @Composable @ReadOnlyComposable get() = palette.errorContainer
    val OnErrorContainer: Color @Composable @ReadOnlyComposable get() = palette.onErrorContainer
}

internal fun DonNicoPalette.toColorScheme(dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = action,
        onPrimary = onAction,
        primaryContainer = accentContainer,
        onPrimaryContainer = onAccentContainer,
        secondary = textMuted,
        onSecondary = onAction,
        secondaryContainer = section,
        onSecondaryContainer = text,
        tertiary = onSuccessContainer,
        onTertiary = onAction,
        tertiaryContainer = successContainer,
        onTertiaryContainer = onSuccessContainer,
        background = background,
        onBackground = text,
        surface = surface,
        onSurface = text,
        surfaceVariant = field,
        onSurfaceVariant = textMuted,
        surfaceDim = background,
        surfaceBright = surface,
        surfaceContainerLowest = surface,
        surfaceContainerLow = field,
        surfaceContainer = section,
        surfaceContainerHigh = background,
        surfaceContainerHighest = disabled,
        inverseSurface = drawer,
        inverseOnSurface = onDrawer,
        inversePrimary = brand,
        outline = controlBorder,
        outlineVariant = border,
        error = onErrorContainer,
        onError = onAction,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
    )
}
