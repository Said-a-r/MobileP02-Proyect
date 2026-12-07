package org.donnico.projectv1.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoDimensions
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing

@Composable
fun DonNicoDrawer(
    title: String,
    drawerState: DrawerState,
    modifier: Modifier = Modifier,
    monogram: String = "DN",
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalDrawerSheet(
        drawerState = drawerState,
        modifier = modifier.widthIn(max = DonNicoDimensions.DrawerWidth),
        drawerContainerColor = DonNicoColors.Drawer,
        drawerContentColor = DonNicoColors.OnDrawer,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(DonNicoSpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
        ) {
            Row(
                modifier = Modifier.padding(DonNicoSpacing.Small),
                horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DonNicoMonogram(label = monogram)
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            content()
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
        label = { Text(label) },
        selected = selected,
        onClick = onClick,
        modifier = modifier.fillMaxWidth().defaultMinSize(minHeight = DonNicoDimensions.TouchTarget),
        icon = icon,
        shape = MaterialTheme.shapes.small,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = DonNicoColors.Brand,
            unselectedContainerColor = DonNicoColors.Drawer,
            selectedTextColor = DonNicoColors.Drawer,
            unselectedTextColor = DonNicoColors.OnDrawer,
            selectedIconColor = DonNicoColors.Drawer,
            unselectedIconColor = DonNicoColors.OnDrawer,
        ),
    )
}
