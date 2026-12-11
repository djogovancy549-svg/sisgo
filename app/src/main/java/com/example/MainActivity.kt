package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.PresentationTopic
import com.example.ui.components.DetailInfoDialog
import com.example.ui.components.PresentationPlayerDialog
import com.example.ui.components.SecurityStatusDialog
import com.example.ui.components.SideNavigationDrawerContent
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.SisekarAeramoTheme
import com.example.ui.viewmodel.DashboardSection
import com.example.ui.viewmodel.SisekarViewModel
import com.example.util.ExecutivePdfExporter
import kotlinx.coroutines.launch

private const val ROUTE_WELCOME = "welcome"
private const val ROUTE_DASHBOARD = "dashboard"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Perlindungan anti-tapjacking: abaikan sentuhan saat layar tertutup overlay aplikasi lain
        window.decorView.filterTouchesWhenObscured = true
        enableEdgeToEdge()
        setContent {
            SisekarAeramoTheme {
                SisekarPortalApp()
            }
        }
    }
}

@Composable
fun SisekarPortalApp(
    viewModel: SisekarViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_WELCOME
    var pendingScrollSection by remember { mutableStateOf<DashboardSection?>(null) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SideNavigationDrawerContent(
                uiState = uiState,
                isOnWelcomeScreen = currentRoute == ROUTE_WELCOME,
                onCloseDrawer = { scope.launch { drawerState.close() } },
                onNavigateWelcome = {
                    if (currentRoute != ROUTE_WELCOME) {
                        navController.navigate(ROUTE_WELCOME) {
                            popUpTo(ROUTE_WELCOME) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                onNavigateDashboardSection = { section ->
                    viewModel.setActiveDrawerSection(section)
                    pendingScrollSection = section
                    if (currentRoute != ROUTE_DASHBOARD) {
                        navController.navigate(ROUTE_DASHBOARD) {
                            launchSingleTop = true
                        }
                    }
                },
                onSelectUnit = { unit -> viewModel.selectUnit(unit) },
                onSwitchUnsurChartMode = { mode -> viewModel.switchUnsurChartMode(mode) },
                onSwitchTrendMode = { mode -> viewModel.switchTrendMode(mode) },
                onOpenPresentation = { topic -> viewModel.openPresentation(topic) },
                onOpenSecurityCenter = { viewModel.openSecurityCenter() },
                onPrintPdf = { ExecutivePdfExporter.printPdf(context, uiState.showcaseData) },
                onSharePdf = { ExecutivePdfExporter.sharePdf(context, uiState.showcaseData) }
            )
        }
    ) {
        NavHost(
            navController = navController,
            startDestination = ROUTE_WELCOME
        ) {
            composable(ROUTE_WELCOME) {
                WelcomeScreen(
                    uiState = uiState,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onEnterDashboard = {
                        viewModel.setActiveDrawerSection(DashboardSection.TOP)
                        navController.navigate(ROUTE_DASHBOARD) {
                            launchSingleTop = true
                        }
                    },
                    onOpenPresentation = { viewModel.openPresentation(PresentationTopic.PROMO) },
                    onQuickJumpSection = { section ->
                        viewModel.setActiveDrawerSection(section)
                        pendingScrollSection = section
                        navController.navigate(ROUTE_DASHBOARD) {
                            launchSingleTop = true
                        }
                    },
                    onOpenSecurityCenter = { viewModel.openSecurityCenter() }
                )
            }

            composable(ROUTE_DASHBOARD) {
                DashboardScreen(
                    uiState = uiState,
                    scrollTarget = pendingScrollSection,
                    onScrollHandled = { pendingScrollSection = null },
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onNavigateWelcome = {
                        if (!navController.popBackStack()) {
                            navController.navigate(ROUTE_WELCOME) { launchSingleTop = true }
                        }
                    },
                    onSelectUnit = { unit -> viewModel.selectUnit(unit) },
                    onRefresh = { viewModel.refreshCurrentView() },
                    onRefreshVisitorAnalytics = { viewModel.refreshVisitorAnalytics() },
                    onToggleFlexBoxMode = { enabled -> viewModel.setFlexBoxMenuMode(enabled) },
                    onJumpSection = { section ->
                        viewModel.setActiveDrawerSection(section)
                        pendingScrollSection = section
                    },
                    onOpenPresentation = { topic -> viewModel.openPresentation(topic) },
                    onOpenSecurityCenter = { viewModel.openSecurityCenter() },
                    onOpenKpiDetail = { type -> viewModel.openKpiDetail(type) },
                    onOpenUnsurDetail = { unsur -> viewModel.openUnsurDetail(unsur) },
                    onOpenUnsurByCode = { code -> viewModel.openUnsurByCode(code) },
                    onOpenTrendDetail = { idx -> viewModel.openTrendDetail(idx) },
                    onSwitchUnsurChartMode = { mode -> viewModel.switchUnsurChartMode(mode) },
                    onSwitchTrendMode = { mode -> viewModel.switchTrendMode(mode) }
                )
            }
        }
    }

    // Global Detail Modal (KPI, Unsur, Trend)
    uiState.activeDetailModal?.let { modalContent ->
        DetailInfoDialog(
            content = modalContent,
            data = uiState.showcaseData,
            onSelectUnit = { unit -> viewModel.selectUnit(unit) },
            onDismiss = { viewModel.closeDetailModal() }
        )
    }

    // Security Status & Zero-PII Center Modal
    if (uiState.isSecurityDialogOpen) {
        SecurityStatusDialog(
            posture = uiState.securityPosture,
            onDismiss = { viewModel.closeSecurityCenter() }
        )
    }

    // Interactive Video Presentation & Promotion Modal
    if (uiState.isPresentationOpen) {
        PresentationPlayerDialog(
            showcaseData = uiState.showcaseData,
            analysisResult = uiState.presentationResult,
            activeTopic = uiState.presentationTopic,
            isAnalyzing = uiState.isAnalyzingPresentation,
            customHeroImageUrl = uiState.config.heroImageUrl,
            onSelectTopic = { topic -> viewModel.runPresentationAnalysis(topic, "") },
            onSubmitCustomQuestion = { q ->
                viewModel.runPresentationAnalysis(PresentationTopic.CUSTOM, q)
            },
            onDismiss = { viewModel.closePresentation() }
        )
    }
}
