package org.donnico.projectv1.reports.presentation.screen

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import org.donnico.projectv1.sales.domain.model.Sale

@Composable
actual fun ReportPdfButton(sales: List<Sale>, from: String, to: String, seller: String?) {
    Text("Exportación PDF disponible en Android")
}
