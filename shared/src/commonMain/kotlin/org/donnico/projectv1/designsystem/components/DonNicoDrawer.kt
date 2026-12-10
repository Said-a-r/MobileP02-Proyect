package org.donnico.projectv1.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoDimensions
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing

private val UserAvatarSize = 40.dp

/**
 * Menú lateral: cabecera con la marca, opciones desplazables en el centro y un pie fijo
 * (por ejemplo [DonNicoDrawerUser]) pegado al borde inferior.
 */
@Composable
fun DonNicoDrawer(
    title: String,
    drawerState: DrawerState,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    monogram: String = "DN",
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalDrawerSheet(
        drawerState = drawerState,
        modifier = modifier.widthIn(max = DonNicoDimensions.DrawerWidth),
        drawerContainerColor = DonNicoColors.Drawer,
        drawerContentColor = DonNicoColors.OnDrawer,
    ) {
        Column(Modifier.fillMaxHeight()) {
            DrawerHeader(title = title, subtitle = subtitle, monogram = monogram)
            HorizontalDivider(color = DonNicoColors.DrawerDivider)
            Column(
                modifier = Modifier.weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = DonNicoSpacing.Small, vertical = DonNicoSpacing.Large),
                verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
                content = content,
            )
            if (footer != null) {
                HorizontalDivider(color = DonNicoColors.DrawerDivider)
                Column(
                    modifier = Modifier.fillMaxWidth().padding(DonNicoSpacing.Medium),
                    verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                    content = footer,
                )
            }
        }
    }
}

@Composable
private fun DrawerHeader(title: String, subtitle: String?, monogram: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(
            horizontal = DonNicoSpacing.Large,
            vertical = DonNicoSpacing.ExtraLarge,
        ),
        horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DonNicoMonogram(label = monogram)
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            subtitle?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = DonNicoColors.OnDrawerMuted)
            }
        }
    }
}

@Composable
fun DonNicoDrawerItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
) {
    NavigationDrawerItem(
        label = {
            Text(label, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
        },
        selected = selected,
        onClick = onClick,
        modifier = modifier.fillMaxWidth().defaultMinSize(minHeight = DonNicoDimensions.TouchTarget),
        icon = icon,
        shape = MaterialTheme.shapes.small,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = DonNicoColors.Brand,
            unselectedContainerColor = DonNicoColors.Drawer,
            selectedTextColor = DonNicoColors.Drawer,
            unselectedTextColor = DonNicoColors.OnDrawerMuted,
            selectedIconColor = DonNicoColors.Drawer,
            unselectedIconColor = DonNicoColors.OnDrawerMuted,
        ),
    )
}

/** Tarjeta del usuario con sesión activa y el botón para cerrar sesión. */
@Composable
fun DonNicoDrawerUser(
    name: String,
    role: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    logoutLabel: String = "Cerrar sesión",
) {
    Row(
        modifier = modifier.fillMaxWidth()
            .background(DonNicoColors.DrawerHighlight, MaterialTheme.shapes.small)
            .padding(DonNicoSpacing.Medium)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(UserAvatarSize)
                .background(DonNicoColors.Drawer, CircleShape)
                .border(1.dp, DonNicoColors.DrawerDivider, CircleShape)
                .clearAndSetSemantics {},
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = name.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DonNicoColors.Brand,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(role, style = MaterialTheme.typography.bodySmall, color = DonNicoColors.OnDrawerMuted)
        }
    }
    OutlinedButton(
        onClick = onLogout,
        modifier = Modifier.fillMaxWidth()
            .defaultMinSize(minHeight = DonNicoDimensions.TouchTarget)
            .semantics { contentDescription = "$logoutLabel de $name" },
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, DonNicoColors.OnDrawerMuted.copy(alpha = 0.4f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = DonNicoColors.OnDrawerMuted),
    ) {
        Text(logoutLabel, style = MaterialTheme.typography.labelLarge)
    }
}
