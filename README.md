# Comercial Don Nico — Aplicación Móvil (KMP)

Aplicación móvil de gestión comercial desarrollada con **Kotlin Multiplatform (KMP)** y **Compose Multiplatform** para **Comercial Don Nico**. Permite gestionar inventario de calzado, registrar ventas con control de stock, escanear códigos de barras y administrar usuarios con control de acceso por rol.

## Tecnologías principales

- **UI:** Compose Multiplatform (Material 3 + Design System propio)
- **Inyección de dependencias:** Koin (`koin-core`, `koin-compose`, `koin-compose-viewmodel`, `koin-android`)
- **Persistencia local (Android):** Room + SQLite con precarga de datos demo
- **Escáner de códigos de barras (Android):** CameraX + ML Kit Barcode Scanning
- **Pruebas:** `kotlin-test`, Compose UI Test (JUnit 4) y Robolectric (`:shared:testAndroidHostTest`)

## Credenciales de prueba

La aplicación incluye cuentas precargadas para probar ambos roles:

| Rol | Usuario | Contraseña | Nombre |
| :--- | :--- | :--- | :--- |
| Administrador | `admin` | `admin123` | Said |
| Empleado | `maria` | `emp123` | Ana López |
| Empleado | `juan` | `emp123` | Juan Pérez |

## Códigos de barras precargados

Al iniciar la base de datos por primera vez en Android se insertan tres productos de prueba:

| Código de barras | Producto | Precio | Stock inicial |
| :--- | :--- | :---: | :---: |
| `7790000000010` | Zapatilla urbana | Bs 350 | 12 pares |
| `7790000000027` | Sandalia dama | Bs 220 | 8 pares |
| `7790000000034` | Bota caballero | Bs 480 | 5 pares |

## Permisos y navegación por rol

- **Administrador:** panel con ventas de hoy, ingresos, poco stock y ventas recientes; acceso a *Reporte de ventas* con filtros por período y vendedor, además de las funciones de catálogo, venta, stock y empleados.
- **Empleado:** panel con sus propios resultados y acceso a *Mis ventas*, *Nueva venta*, *Escáner de productos* y *Entrada de stock*. Las secciones exclusivas de administración quedan ocultas y bloqueadas.
- **Idiomas:** español e inglés en login, menú y pantallas integradas. En Android se puede cambiar desde el login o el pie del menú; en iOS se usa el idioma configurado en el sistema.
- Los paneles y reportes consultan ventas guardadas en Room y productos del catálogo. *Mis ventas* se filtra por el usuario de la sesión.

## Comandos de compilación y pruebas (Windows / PowerShell)

Ejecutar desde la raíz del proyecto:

```powershell
# Compilar APK de depuración para Android
.\gradlew.bat :androidApp:assembleDebug

# Instalar APK en un dispositivo Android conectado por USB
.\gradlew.bat :androidApp:installDebug

# Ejecutar todas las pruebas unitarias y pruebas UI (Compose + Robolectric)
.\gradlew.bat :shared:testAndroidHostTest
```

## Pruebas automatizadas de UI

Ubicadas en `shared/src/androidHostTest/kotlin/org/donnico/projectv1/ui/`:

- `AppNavigationUiTest`: arranque completo de `App()` con Koin y Room reales, login por rol, visibilidad del menú lateral, navegación entre módulos y cierre de sesión.
- `ProductRegistrationAndScannerUiTest`: registro de producto por código manual, validación de código duplicado y consulta de productos existentes e inexistentes en el escáner.
- `NewSaleScreenUiTest`: búsqueda de calzado, carrito, aplicación de descuento, cobro con reducción real de stock en Room, validación de stock insuficiente y cancelación de venta.
- `LoginScreenUiTest`, `ProductManagementScreenUiTest` y `StockEntryScreenUiTest`: pruebas de pantallas individuales de autenticación, catálogo y entrada de stock.
- `LocalizationUiTest`: comprueba el recorrido en inglés desde el login hasta el menú, catálogo y stock, y la selección de idioma desde el menú.
- `ReportsIntegrationUiTest`: registra una venta en Room y comprueba que aparece en el panel, *Mis ventas* y el reporte de administración.
## Resultados reales de pruebas

Última ejecución verificada en Windows con `.\gradlew.bat :shared:testAndroidHostTest`:

| Tipo de pruebas | Suites | Casos ejecutados | Fallos | Errores | Omitidas |
| :--- | :---: | :---: | :---: | :---: | :---: |
| Unitarias e integración (dominio, ViewModels y Room) | 23 | 87 | 0 | 0 | 0 |
| Interfaz de usuario (Compose UI Test + Robolectric) | 8 | 20 | 0 | 0 | 0 |
| **Total** | **31** | **107** | **0** | **0** | **0** |

Compilación de APK verificada con `.\gradlew.bat :androidApp:assembleDebug` (`BUILD SUCCESSFUL`).

## Guion sugerido para la demo

1. **Inicio de sesión como Administrador (`admin` / `admin123`):** mostrar el panel y abrir el menú lateral (`☰`) para revisar las secciones habilitadas.
2. **Escáner y catálogo:** consultar manualmente `7790000000010`, verificar precio/stock y abrir el producto en *Gestión de productos*.
3. **Añadir producto:** registrar un código nuevo (por ejemplo `7799999999991`) y comprobar que aparece en el catálogo.
4. **Entrada de stock y Nueva Venta:** registrar ingreso de pares y luego realizar una venta con descuento verificando que el stock se actualiza y aparece en *Reporte de ventas*.
5. **Cambio de idioma:** elegir *English* desde el menú lateral, recorrer catálogo y stock, cerrar sesión y comprobar el login en inglés.
6. **Cambio de rol a Empleado (`maria` / `emp123`):** iniciar sesión como empleado, comprobar su panel y *Mis ventas*, y verificar que no ve gestión de productos, empleados ni reportes generales.

## Alcance Android vs. iOS

- **Android (verificado):** compilación de APK (`:androidApp:assembleDebug`), persistencia local con Room + SQLite, precarga de usuarios y productos demo, escáner con CameraX y ML Kit, cambio de idioma y ejecución completa de las 107 pruebas automatizadas (unitarias, integración y UI) en Windows y dispositivo físico Android.
- **iOS (pendiente de trabajo adicional explícito):** el módulo `:shared` declara los targets `iosArm64` e `iosSimulatorArm64`, pero actualmente `PlatformDataModule.ios.kt` solo provee `InMemoryUserLocalDataSource` (sin persistencia Room ni fuentes de datos nativas de productos, ventas o stock) y `BarcodeCameraScanner.ios.kt` es un marcador de posición visual (`Box` negro sin cámara). Además, compilar binarios nativos y ejecutar `iosSimulatorArm64Test` requiere **macOS con Xcode**; en Windows Gradle deshabilita esas tareas automáticamente.