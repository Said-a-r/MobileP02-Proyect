package org.donnico.projectv1.exchange.presentation.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.designsystem.components.DonNicoPasswordField
import org.donnico.projectv1.designsystem.components.DonNicoPrimaryButton
import org.donnico.projectv1.designsystem.components.DonNicoSecondaryButton
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.exchange.domain.usecase.ExchangeFilesUseCase
import org.koin.compose.koinInject

@Composable
actual fun ExchangeScreen(user: User?, onImported: () -> Unit, compact: Boolean) {
    val exchange: ExchangeFilesUseCase = koinInject()
    val resolver = LocalContext.current.contentResolver
    val scope = rememberCoroutineScope()
    var passphrase by remember { mutableStateOf("") }
    var pendingPassphrase by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) scope.launch {
            busy = true
            val result = withContext(Dispatchers.IO) {
                exchange.export(pendingPassphrase).mapCatching { bytes ->
                    resolver.openOutputStream(uri, "w")?.use { it.write(bytes) }
                        ?: error("No se pudo crear el archivo")
                }
            }
            status = result.fold({ "Archivo exportado" }, { it.message ?: "Error al exportar" })
            busy = false
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            val result = withContext(Dispatchers.IO) {
                runCatching { resolver.openInputStream(uri)?.use { it.readBytes() } ?: error("No se pudo abrir el archivo") }
                    .fold({ exchange.import(it, pendingPassphrase) }, { Result.failure(it) })
            }
            status = result.fold({ "Archivo importado" }, { it.message ?: "Error al importar" })
            busy = false
            if (result.isSuccess) onImported()
        }
    }
    Column(
        modifier = (if (compact) Modifier.fillMaxWidth() else Modifier.fillMaxSize().verticalScroll(rememberScrollState()))
            .padding(DonNicoSpacing.Large),
        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
    ) {
        Text("Exportar e importar archivos", style = MaterialTheme.typography.headlineSmall)
        Text(
            when {
                user == null -> "En un dispositivo nuevo, importa primero el archivo del administrador."
                user.isAdmin -> "Exporta la base consolidada para los vendedores. Importa los archivos de cada vendedor antes."
                else -> "Exporta tus ventas y entradas de stock para el administrador. Importa después su base consolidada."
            }
        )
        Text("Acuerden una clave de archivo de al menos 8 caracteres y compártanla por un medio seguro. Es distinta de la contraseña de inicio de sesión.")
        DonNicoPasswordField(
            value = passphrase,
            onValueChange = { passphrase = it; status = null },
            label = "Clave del archivo",
        )
        if (user != null) {
            DonNicoSecondaryButton(
                label = "Exportar archivo",
                onClick = {
                    if (passphrase.length < 8) status = "La clave debe tener al menos 8 caracteres"
                    else {
                        pendingPassphrase = passphrase
                        exportLauncher.launch(if (user.isAdmin) "donnico_admin.dnx" else "donnico_${user.username}.dnx")
                    }
                },
                enabled = !busy,
            )
        }
        DonNicoPrimaryButton(
            label = "Importar archivo",
            onClick = {
                if (passphrase.length < 8) status = "La clave debe tener al menos 8 caracteres"
                else {
                    pendingPassphrase = passphrase
                    importLauncher.launch(arrayOf("application/octet-stream", "*/*"))
                }
            },
            modifier = Modifier.fillMaxWidth(),
            loading = busy,
        )
        status?.let { Text(it, color = if (it.contains("Error") || it.contains("incorrecta")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface) }
    }
}
