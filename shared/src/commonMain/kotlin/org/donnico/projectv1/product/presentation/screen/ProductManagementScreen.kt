package org.donnico.projectv1.product.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.presentation.viewmodel.ProductManagementViewModel
import org.koin.compose.viewmodel.koinViewModel

private val OrangeColor = Color(0xFFD4703A)
private val CreamColor = Color(0xFFF5EFE8)
private val BrownColor = Color(0xFF4A3020)

@Composable
fun ProductManagementScreen(
    initialSearch: String,
    viewModel: ProductManagementViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(initialSearch) {
        viewModel.setSearch(initialSearch)
        viewModel.refresh()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamColor)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Gestión de productos",
            style = MaterialTheme.typography.headlineSmall,
            color = BrownColor,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${state.products.size} modelos registrados",
            color = Color(0xFF725547),
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedTextField(
            value = state.search,
            onValueChange = viewModel::setSearch,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Buscar producto por nombre o código") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = OrangeColor,
                cursorColor = OrangeColor
            )
        )

        when {
            state.isLoading -> Text("Cargando productos...", color = BrownColor)
            state.error != null -> Text(
                text = state.error.orEmpty(),
                color = MaterialTheme.colorScheme.error
            )
            state.filteredProducts.isEmpty() -> Text(
                text = "No se encontraron productos",
                color = Color(0xFF725547)
            )
            else -> state.filteredProducts.forEach { product -> ProductRow(product) }
        }
    }
}

@Composable
private fun ProductRow(product: Product) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEFAF5))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = product.name,
                color = BrownColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (product.description.isNotBlank()) {
                Text(
                    text = product.description,
                    color = Color(0xFF725547),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                text = "Código ${product.barcode}",
                color = Color(0xFF8B6B4A),
                style = MaterialTheme.typography.bodySmall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Bs ${product.price}",
                    color = OrangeColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${product.stock} pares",
                    color = if (product.stock > 0) Color(0xFF3A6B45) else Color(0xFFC4622A),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
