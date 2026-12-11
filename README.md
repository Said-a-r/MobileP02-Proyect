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

- **Administrador:** acceso completo al menú lateral (*Nueva Venta*, *Gestión de productos*, *Escáner de productos*, *Añadir producto con escáner*, *Entrada de Stock* y *Gestión de empleados*).
- **Empleado:** acceso restringido a operaciones diarias (*Nueva Venta*, *Escáner de productos* y *Entrada de Stock*). Las secciones exclusivas de administración quedan ocultas y bloqueadas.
- **Idiomas:** español e inglés en login, menú y pantallas integradas. En Android se puede cambiar desde el login o el pie del menú; en iOS se usa el idioma configurado en el sistema.
- **Módulos en integración pendiente:** la estructura de navegación (`HomeSection`) y Koin está preparada para conectar *Panel de Control*, *Reportes* / *Mis Ventas* cuando se integren sus ramas.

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

## Guion sugerido para la demo

1. **Inicio de sesión como Administrador (`admin` / `admin123`):** abrir el menú lateral (`☰`) y mostrar las 6 secciones habilitadas.
2. **Escáner y catálogo:** consultar manualmente `7790000000010`, verificar precio/stock y abrir el producto en *Gestión de productos*.
3. **Añadir producto:** registrar un código nuevo (por ejemplo `7799999999991`) y comprobar que aparece en el catálogo.
4. **Entrada de stock y Nueva Venta:** registrar ingreso de pares y luego realizar una venta con descuento verificando que el stock se actualiza.
5. **Cambio de idioma:** elegir *English* desde el menú lateral, recorrer catálogo y stock, cerrar sesión y comprobar el login en inglés.
6. **Cambio de rol a Empleado (`maria` / `emp123`):** iniciar sesión como empleado y abrir el menú lateral para confirmar que solo se muestran *Nueva Venta*, *Escáner de productos* y *Entrada de Stock*.

## Alcance Android vs. iOS

- **Android:** compilación, persistencia en Room, escáner con CameraX/ML Kit y ejecución de pruebas unitarias y de UI verificadas en Windows y en dispositivo físico Android.
- **iOS:** el módulo `:shared` declara los targets `iosArm64` e `iosSimulatorArm64`, pero la compilación de binarios nativos y las pruebas en simulador iOS (`iosSimulatorArm64Test`) requieren un entorno **macOS con Xcode**; en Windows Gradle deshabilita automáticamente esas tareas nativas.
