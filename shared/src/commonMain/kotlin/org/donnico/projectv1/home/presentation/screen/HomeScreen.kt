package org.donnico.projectv1.home.presentation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.donnico.projectv1.product.presentation.screen.ProductRegistrationScreen
import org.donnico.projectv1.scanner.presentation.screen.ProductScannerScreen

@Composable
fun HomeScreen() {
    var selectedSection by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = selectedSection,
            containerColor = Color(0xFFF5EFE8),
            contentColor = Color(0xFFD4703A)
        ) {
            Tab(
                selected = selectedSection == 0,
                onClick = { selectedSection = 0 },
                text = { Text("Consultar") }
            )
            Tab(
                selected = selectedSection == 1,
                onClick = { selectedSection = 1 },
                text = { Text("Añadir producto") }
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedSection) {
                0 -> ProductScannerScreen()
                1 -> ProductRegistrationScreen()
            }
        }
    }
}
