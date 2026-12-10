package org.donnico.projectv1.designsystem.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

object DonNicoColors {
    val Brand = Color(0xFFE07A3A)
    val Action = Color(0xFFA9471B)
    val OnAction = Color.White
    val Background = Color(0xFFF5E6D3)
    val Surface = Color(0xFFFEFAF5)
    val Field = Color(0xFFFDF6EE)
    val Section = Color(0xFFFDF0E0)
    val Border = Color(0xFFE8D5BC)
    val ControlBorder = Color(0xFF96785B)
    val Text = Color(0xFF4A3020)
    val TextMuted = Color(0xFF725547)
    val Disabled = Color(0xFFF0D8C0)
    val OnDisabled = TextMuted
    val AccentContainer = Color(0xFFFDE8D5)
    val OnAccentContainer = Color(0xFF8D3817)
    val Drawer = Color(0xFF2C1A0E)
    val DrawerHighlight = Color(0xFF352011)
    val OnDrawer = Color(0xFFFDF6EE)
    val OnDrawerMuted = Color(0xFFBF9A72)
    val DrawerDivider = Color(0x14FFFFFF)
    val SuccessContainer = Color(0xFFE8F5EC)
    val OnSuccessContainer = Color(0xFF315C3B)
    val ErrorContainer = Color(0xFFFFEDEA)
    val OnErrorContainer = Color(0xFF962C23)
}

internal val DonNicoLightColorScheme = lightColorScheme(
    primary = DonNicoColors.Action,
    onPrimary = DonNicoColors.OnAction,
    primaryContainer = DonNicoColors.AccentContainer,
    onPrimaryContainer = DonNicoColors.OnAccentContainer,
    secondary = DonNicoColors.TextMuted,
    onSecondary = DonNicoColors.OnAction,
    secondaryContainer = DonNicoColors.Section,
    onSecondaryContainer = DonNicoColors.Text,
    tertiary = DonNicoColors.OnSuccessContainer,
    onTertiary = DonNicoColors.OnAction,
    tertiaryContainer = DonNicoColors.SuccessContainer,
    onTertiaryContainer = DonNicoColors.OnSuccessContainer,
    background = DonNicoColors.Background,
    onBackground = DonNicoColors.Text,
    surface = DonNicoColors.Surface,
    onSurface = DonNicoColors.Text,
    surfaceVariant = DonNicoColors.Field,
    onSurfaceVariant = DonNicoColors.TextMuted,
    surfaceDim = DonNicoColors.Background,
    surfaceBright = DonNicoColors.Surface,
    surfaceContainerLowest = DonNicoColors.Surface,
    surfaceContainerLow = DonNicoColors.Field,
    surfaceContainer = DonNicoColors.Section,
    surfaceContainerHigh = DonNicoColors.Background,
    surfaceContainerHighest = DonNicoColors.Disabled,
    inverseSurface = DonNicoColors.Drawer,
    inverseOnSurface = DonNicoColors.OnDrawer,
    inversePrimary = DonNicoColors.Brand,
    outline = DonNicoColors.ControlBorder,
    outlineVariant = DonNicoColors.Border,
    error = DonNicoColors.OnErrorContainer,
    onError = DonNicoColors.OnAction,
    errorContainer = DonNicoColors.ErrorContainer,
    onErrorContainer = DonNicoColors.OnErrorContainer,
)
