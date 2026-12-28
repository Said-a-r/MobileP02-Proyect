package org.donnico.projectv1.home.presentation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import donnico.shared.generated.resources.Res
import donnico.shared.generated.resources.home_employees
import donnico.shared.generated.resources.home_admin_account
import donnico.shared.generated.resources.home_dashboard
import donnico.shared.generated.resources.home_reports
import donnico.shared.generated.resources.home_my_sales
import donnico.shared.generated.resources.home_logout
import donnico.shared.generated.resources.home_management
import donnico.shared.generated.resources.home_open_menu
import donnico.shared.generated.resources.home_registration
import donnico.shared.generated.resources.home_sale
import donnico.shared.generated.resources.home_scanner
import donnico.shared.generated.resources.home_stock
import donnico.shared.generated.resources.home_exchange
import donnico.shared.generated.resources.login_role_admin
import donnico.shared.generated.resources.login_role_employee
import donnico.shared.generated.resources.theme_dark
import donnico.shared.generated.resources.theme_light
import kotlinx.coroutines.launch
import org.donnico.projectv1.auth.presentation.viewmodel.SessionEvent
import org.donnico.projectv1.auth.presentation.viewmodel.SessionViewModel
import org.donnico.projectv1.auth.presentation.screen.AdminSetupScreen
import org.donnico.projectv1.designsystem.components.DonNicoDrawer
import org.donnico.projectv1.designsystem.components.DonNicoDrawerItem
import org.donnico.projectv1.designsystem.components.DonNicoDrawerUser
import org.donnico.projectv1.designsystem.components.DonNicoHeader
import org.donnico.projectv1.designsystem.components.DonNicoThemeToggle
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.employees.presentation.screen.EmployeesScreen
import org.donnico.projectv1.exchange.presentation.screen.ExchangeScreen
import org.donnico.projectv1.home.presentation.state.HomeSection
import org.donnico.projectv1.home.presentation.viewmodel.HomeEvent
import org.donnico.projectv1.home.presentation.viewmodel.HomeViewModel
import org.donnico.projectv1.product.presentation.screen.ProductManagementScreen
import org.donnico.projectv1.product.presentation.screen.ProductRegistrationScreen
import org.donnico.projectv1.reports.presentation.screen.AdminDashboardScreen
import org.donnico.projectv1.reports.presentation.screen.EmployeeDashboardScreen
import org.donnico.projectv1.reports.presentation.screen.MySalesScreen
import org.donnico.projectv1.reports.presentation.screen.SalesReportScreen
import org.donnico.projectv1.sales.presentation.screen.NewSaleScreen
import org.donnico.projectv1.scanner.presentation.screen.ProductScannerScreen
import org.donnico.projectv1.stock.presentation.screen.StockEntryScreen
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel(),
    sessionViewModel: SessionViewModel = koinViewModel(),
    onLanguageSelected: ((String) -> Unit)? = null,
    darkTheme: Boolean = false,
    onToggleDarkTheme: (() -> Unit)? = null,
) {
    val state by viewModel.state.collectAsState()
    val currentUser by sessionViewModel.currentUser.collectAsState()
    val role = currentUser?.role
    val visibleSections = HomeSection.forRole(role)
    val selectedSection = state.selectedSection.takeIf { it.isAllowedFor(role) }
        ?: HomeSection.defaultFor(role)
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val openMenuLabel = stringResource(Res.string.home_open_menu)
    val roleLabel = currentUser?.let { user ->
        stringResource(
            if (user.isAdmin) Res.string.login_role_admin else Res.string.login_role_employee,
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            DonNicoDrawer(
                title = "Comercial Don Nico",
                subtitle = roleLabel,
                drawerState = drawerState,
                footer = {
                    if (onLanguageSelected != null) {
                        Row {
                            TextButton(onClick = { onLanguageSelected("es") }) {
                                Text("Español")
                            }
                            TextButton(onClick = { onLanguageSelected("en") }) {
                                Text("English")
                            }
                        }
                    }
                    if (onToggleDarkTheme != null) {
                        DonNicoThemeToggle(
                            darkTheme = darkTheme,
                            label = stringResource(if (darkTheme) Res.string.theme_light else Res.string.theme_dark),
                            onToggle = onToggleDarkTheme,
                            contentColor = DonNicoColors.OnDrawerMuted,
                        )
                    }
                    val user = currentUser
                    if (user != null && roleLabel != null) {
                        DonNicoDrawerUser(
                            name = user.name,
                            role = roleLabel,
                            logoutLabel = stringResource(Res.string.home_logout),
                            onLogout = {
                                scope.launch { drawerState.close() }
                                viewModel.emitEvent(HomeEvent.SectionSelected(HomeSection.DASHBOARD))
                                sessionViewModel.emitEvent(SessionEvent.LogoutClicked)
                            },
                        )
                    }
                },
            ) {
                visibleSections.forEach { section ->
                    val label = when (section) {
                        HomeSection.DASHBOARD -> Res.string.home_dashboard
                        HomeSection.SCANNER -> Res.string.home_scanner
                        HomeSection.REGISTRATION -> Res.string.home_registration
                        HomeSection.MANAGEMENT -> Res.string.home_management
                        HomeSection.SALE -> Res.string.home_sale
                        HomeSection.STOCK -> Res.string.home_stock
                        HomeSection.EXCHANGE -> Res.string.home_exchange
                        HomeSection.EMPLOYEES -> Res.string.home_employees
                        HomeSection.ADMIN_ACCOUNT -> Res.string.home_admin_account
                        HomeSection.REPORTS -> Res.string.home_reports
                        HomeSection.MY_SALES -> Res.string.home_my_sales
                    }

                    DonNicoDrawerItem(
                        label = stringResource(label),
                        selected = selectedSection == section,
                        onClick = {
                            viewModel.emitEvent(HomeEvent.SectionSelected(section))
                            scope.launch { drawerState.close() }
                        },
                    )
                }
            }
        },
    ) {
        Column(
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            DonNicoHeader(
                title = "Comercial Don Nico",
                modifier = Modifier.padding(horizontal = DonNicoSpacing.Medium),
                leading = {
                    IconButton(
                        onClick = { scope.launch { drawerState.open() } },
                        modifier = Modifier.semantics { contentDescription = openMenuLabel },
                    ) {
                        Text("☰", style = MaterialTheme.typography.headlineMedium)
                    }
                },
            )

            Box(modifier = Modifier.weight(1f)) {
                when (selectedSection) {
                    HomeSection.DASHBOARD -> currentUser?.let { user ->
                        if (user.isAdmin) {
                            AdminDashboardScreen(
                                activeUser = user,
                                onNavigate = { viewModel.emitEvent(HomeEvent.SectionSelected(it)) },
                            )
                        } else {
                            EmployeeDashboardScreen(
                                activeUser = user,
                                onNavigate = { viewModel.emitEvent(HomeEvent.SectionSelected(it)) },
                            )
                        }
                    }
                    HomeSection.SCANNER -> ProductScannerScreen(
                        onShowProduct = { barcode ->
                            if (HomeSection.MANAGEMENT.isAllowedFor(role)) {
                                viewModel.emitEvent(HomeEvent.ShowProduct(barcode))
                            }
                        },
                    )
                    HomeSection.REGISTRATION -> ProductRegistrationScreen(
                        onShowProduct = { viewModel.emitEvent(HomeEvent.ShowProduct(it)) },
                    )
                    HomeSection.MANAGEMENT -> ProductManagementScreen(
                        initialSearch = state.managementSearch,
                    )
                    HomeSection.SALE -> NewSaleScreen()
                    HomeSection.STOCK -> StockEntryScreen()
                    HomeSection.EXCHANGE -> ExchangeScreen(user = currentUser)
                    HomeSection.EMPLOYEES -> EmployeesScreen()
                    HomeSection.ADMIN_ACCOUNT -> AdminSetupScreen(initialSetup = false)
                    HomeSection.REPORTS -> currentUser?.let { SalesReportScreen(activeUser = it) }
                    HomeSection.MY_SALES -> currentUser?.let { MySalesScreen(activeUser = it) }
                }
            }
        }
    }
}
