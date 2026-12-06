package org.donnico.projectv1.home.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.donnico.projectv1.home.presentation.state.HomeSection
import org.donnico.projectv1.home.presentation.viewmodel.HomeEvent
import org.donnico.projectv1.home.presentation.viewmodel.HomeViewModel
import org.donnico.projectv1.product.presentation.screen.ProductManagementScreen
import org.donnico.projectv1.product.presentation.screen.ProductRegistrationScreen
import org.donnico.projectv1.scanner.presentation.screen.ProductScannerScreen
import org.koin.compose.viewmodel.koinViewModel

private val DrawerColor = Color(0xFF2C1A0E)
private val OrangeColor = Color(0xFFE07A3A)
private val CreamColor = Color(0xFFF5EFE8)
private val BrownColor = Color(0xFF4A3020)

@Composable
fun HomeScreen(viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet(
                drawerState = drawerState,
                modifier = Modifier.width(280.dp),
                drawerContainerColor = DrawerColor
            ) {
                DrawerHeader()
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HomeSection.entries.forEach { section ->
                        DrawerItem(
                            section = section,
                            selected = state.selectedSection == section,
                            onClick = {
                                viewModel.emitEvent(HomeEvent.SectionSelected(section))
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamColor)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CreamColor)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                    Text("☰", color = BrownColor, fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Comercial Don Nico",
                    color = BrownColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                when (state.selectedSection) {
                    HomeSection.SCANNER -> ProductScannerScreen(
                        onShowProduct = { viewModel.emitEvent(HomeEvent.ShowProduct(it)) }
                    )
                    HomeSection.REGISTRATION -> ProductRegistrationScreen(
                        onShowProduct = { viewModel.emitEvent(HomeEvent.ShowProduct(it)) }
                    )
                    HomeSection.MANAGEMENT -> ProductManagementScreen(
                        initialSearch = state.managementSearch
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(OrangeColor),
            contentAlignment = Alignment.Center
        ) {
            Text("D", color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "Comercial Don Nico",
            color = Color(0xFFFDF6EE),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DrawerItem(
    section: HomeSection,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) OrangeColor else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Text(
            text = section.title,
            color = if (selected) Color.White else Color(0xFFD4B08A),
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
