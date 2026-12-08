# Design System de DonNico

Usa `DonNicoTheme` como raíz de una pantalla o de una vista previa. Los componentes viven en `commonMain` y reciben texto, estado y acciones desde la interfaz que los consume.

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import org.donnico.projectv1.designsystem.components.DonNicoHeader
import org.donnico.projectv1.designsystem.theme.DonNicoTheme

DonNicoTheme {
    Surface {
        Column {
            DonNicoHeader("Gestión de productos", subtitle = "Catálogo")
        }
    }
}
```

## Tema

| API | Uso |
|---|---|
| `DonNicoTheme` | Instala los estilos de DonNico en Material 3. |
| `DonNicoColors` | Consulta colores por función. Usa `Brand` para acentos y `Action` para acciones con texto blanco. |
| `DonNicoTypography` | Usa `MaterialTheme.typography` dentro del tema. `DonNicoCodeStyle` sirve para códigos y datos monoespaciados. |
| `DonNicoShapes` | Usa `MaterialTheme.shapes` para mantener radios consistentes. |
| `DonNicoSpacing` | Controla márgenes, rellenos y separaciones. |
| `DonNicoDimensions` | Reúne medidas compartidas como el objetivo táctil de 48 dp y el tamaño de la guía de escaneo. |

La paleta clara usa crema `#F5E6D3`, marfil `#FEFAF5`, marrón `#4A3020` y naranja de marca `#E07A3A`. El naranja de acción `#A9471B` con blanco alcanza aproximadamente 5,83:1. El elemento seleccionado del menú usa texto marrón oscuro sobre el naranja de marca y alcanza 5,56:1. La familia sans serif del sistema aproxima las capturas y respeta la escala de fuente de la plataforma.

## Botones

`DonNicoPrimaryButton` representa la acción principal. `DonNicoSecondaryButton` dibuja una acción secundaria delineada. Ambos aceptan un icono inicial y bloquean la acción mientras `loading` está activo. Usa una etiqueta que describa el progreso cuando el texto deba cambiar durante la espera.

```kotlin
DonNicoPrimaryButton(
    label = if (saving) "Guardando…" else "Guardar producto",
    onClick = onSave,
    enabled = canSave,
    loading = saving,
    modifier = Modifier.fillMaxWidth(),
)
DonNicoSecondaryButton(label = "Cancelar", onClick = onCancel)
```

## Campos

`DonNicoTextField` proporciona etiqueta externa, texto auxiliar, estado de error, opciones de teclado, transformación visual e iconos opcionales. `DonNicoPasswordField` enmascara el texto y ofrece teclado de contraseña. `DonNicoSearchField` usa la acción de búsqueda del teclado y entrega cada cambio al consumidor. Proporciona una etiqueta descriptiva para cada campo.

```kotlin
DonNicoTextField(
    value = name,
    onValueChange = onNameChange,
    label = "Nombre *",
    supportingText = nameError,
    isError = nameError != null,
)
DonNicoPasswordField(password, onPasswordChange, label = "Contraseña")
DonNicoSearchField(query, onQueryChange, label = "Buscar producto", placeholder = "Nombre o código")
```

## Tarjetas y encabezados

`DonNicoCard` proporciona una superficie con borde y un encabezado tintado opcional. Acepta forma, elevación y relleno. `DonNicoHeader` presenta un título con semántica de encabezado, subtítulo, contenido inicial y acción opcionales. `DonNicoMonogram` dibuja la marca «DN» como un elemento decorativo.

```kotlin
DonNicoMonogram()
DonNicoHeader(
    title = "Gestión de productos",
    subtitle = "8 modelos registrados",
    action = { DonNicoPrimaryButton("Agregar", onAdd) },
)
DonNicoCard(
    modifier = Modifier.fillMaxWidth(),
    header = { Text("Datos del producto") },
) {
    Text("Zapatilla urbana")
}
```

## Menú lateral

`DonNicoDrawer` dibuja la marca y la superficie desplazable. `DonNicoDrawerItem` recibe la selección y su callback. El consumidor sigue controlando el `DrawerState` y el destino.

```kotlin
ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = {
        DonNicoDrawer(title = "Comercial Don Nico", drawerState = drawerState) {
            DonNicoDrawerItem(
                label = "Gestión de productos",
                selected = productsSelected,
                onClick = onProductsSelected,
            )
        }
    },
) {
    ScreenContent()
}
```

## Estados

`DonNicoBadge` identifica un estado con texto. `DonNicoMessage` anuncia cambios mediante una región dinámica y admite los tonos de `DonNicoStatus`. `DonNicoEmptyState` centra una explicación con una acción opcional. `DonNicoLoadingIndicator` muestra progreso indeterminado.

```kotlin
DonNicoBadge("En stock", status = DonNicoStatus.Success)
DonNicoMessage("No se pudo guardar el producto", DonNicoStatus.Error)
DonNicoEmptyState("No se encontraron productos")
DonNicoLoadingIndicator()
```

## Marco de escaneo

`DonNicoScanFrame` delimita el área visual del escaneo y dibuja la guía opcional. El consumidor suministra la cámara y maneja sus permisos, eventos y ciclo de vida.

```kotlin
DonNicoScanFrame {
    BarcodeCameraScanner(
        isScanning = scanning,
        onBarcodeDetected = onBarcodeDetected,
        modifier = Modifier.fillMaxSize(),
    )
}
```
