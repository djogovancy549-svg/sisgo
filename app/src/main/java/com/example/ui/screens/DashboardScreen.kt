package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.PortalConnectionConfig
import com.example.data.model.PresentationTopic
import com.example.data.model.PublicShowcaseData
import com.example.data.model.TopHighlight
import com.example.data.model.UnitHighlight
import com.example.data.model.UnsurScore
import com.example.data.remote.SisekarNetworkClient
import com.example.ui.components.ColorfulIconBadge
import com.example.ui.components.CuriositySpotlightCarousel
import com.example.ui.components.DataExplorerSearchCard
import com.example.ui.components.FlexBoxPortalMenuHub
import com.example.ui.components.JewelIconSpec
import com.example.ui.components.PortalVisitorAnalyticsCard
import com.example.ui.components.SisekarJewelIcons
import com.example.ui.components.TrendAreaChart
import com.example.ui.components.UnitQuickFilterStrip
import com.example.ui.components.UnsurBarChartList
import com.example.ui.components.UnsurRadarChart
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.Gold200
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JewelAmber
import com.example.ui.theme.JewelIndigo
import com.example.ui.theme.JewelOrangeGlow
import com.example.ui.theme.JewelRose
import com.example.ui.theme.JewelRoseGlow
import com.example.ui.theme.JewelSky
import com.example.ui.theme.JewelSkyGlow
import com.example.ui.theme.JewelSkySoft
import com.example.ui.theme.JewelVioletGlow
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy850
import com.example.ui.theme.Navy900
import com.example.ui.theme.PorcelainBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted
import com.example.ui.viewmodel.DashboardSection
import com.example.ui.viewmodel.SisekarUiState
import com.example.ui.viewmodel.TrendMode
import com.example.ui.viewmodel.UnsurChartMode
import com.example.util.ExecutivePdfExporter
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    uiState: SisekarUiState,
    scrollTarget: DashboardSection?,
    onScrollHandled: () -> Unit,
    onOpenDrawer: () -> Unit,
    onNavigateWelcome: () -> Unit,
    onSelectUnit: (String) -> Unit,
    onRefresh: () -> Unit,
    onRefreshVisitorAnalytics: () -> Unit,
    onToggleFlexBoxMode: (Boolean) -> Unit,
    onJumpSection: (DashboardSection) -> Unit,
    onOpenPresentation: (PresentationTopic) -> Unit,
    onOpenSecurityCenter: () -> Unit,
    onOpenKpiDetail: (String) -> Unit,
    onOpenUnsurDetail: (UnsurScore) -> Unit,
    onOpenUnsurByCode: (String) -> Unit,
    onOpenTrendDetail: (Int) -> Unit,
    onSwitchUnsurChartMode: (UnsurChartMode) -> Unit,
    onSwitchTrendMode: (TrendMode) -> Unit
) {
    val context = LocalContext.current
    val data = uiState.showcaseData
    val scrollState = rememberScrollState()

    var kpiY by remember { mutableIntStateOf(0) }
    var discoveryY by remember { mutableIntStateOf(0) }
    var exploreY by remember { mutableIntStateOf(0) }
    var visitorAnalyticsY by remember { mutableIntStateOf(0) }
    var top3Y by remember { mutableIntStateOf(0) }
    var unsurChartY by remember { mutableIntStateOf(0) }
    var trendChartY by remember { mutableIntStateOf(0) }
    var leaderboardY by remember { mutableIntStateOf(0) }

    LaunchedEffect(scrollTarget) {
        if (scrollTarget != null) {
            val targetPx = when (scrollTarget) {
                DashboardSection.TOP -> 0
                DashboardSection.KPI -> kpiY
                DashboardSection.DISCOVERY -> discoveryY
                DashboardSection.EXPLORE -> exploreY
                DashboardSection.VISITOR_ANALYTICS -> visitorAnalyticsY
                DashboardSection.TOP3 -> top3Y
                DashboardSection.UNSUR_CHART, DashboardSection.UNSUR_BREAKDOWN -> unsurChartY
                DashboardSection.TREND_CHART -> trendChartY
                DashboardSection.LEADERBOARD -> leaderboardY
            }
            scrollState.animateScrollTo(targetPx.coerceAtLeast(0))
            onScrollHandled()
        }
    }

    BackHandler { onNavigateWelcome() }

    Scaffold(
        containerColor = PorcelainBg,
        topBar = {
            DashboardTopBar(
                selectedUnit = uiState.selectedUnit,
                availableUnits = uiState.knownUnits,
                isLoading = uiState.isLoading,
                onOpenDrawer = onOpenDrawer,
                onSelectUnit = onSelectUnit,
                onRefresh = onRefresh,
                onOpenSecurityCenter = onOpenSecurityCenter,
                onSharePdf = { ExecutivePdfExporter.sharePdf(context, data) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (!uiState.errorBanner.isNullOrBlank()) {
                Surface(
                    color = GoldSoft,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Gold500),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Sinkronisasi Server",
                                style = MaterialTheme.typography.labelMedium,
                                color = JewelAmber,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = uiState.errorBanner,
                                style = MaterialTheme.typography.bodySmall,
                                color = Navy900
                            )
                        }
                        Button(
                            onClick = onRefresh,
                            colors = ButtonDefaults.buttonColors(containerColor = Navy850, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Muat Ulang", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Hero Executive Section with Drifting Multi-Color Background Icons & Orange-Vest Presenter
            DashboardHeroSection(
                data = data,
                customHeroImageUrl = uiState.config.heroImageUrl,
                onOpenPresentation = onOpenPresentation,
                onOpenIkmDetail = { onOpenKpiDetail("ikm") },
                onPrintPdf = { ExecutivePdfExporter.printPdf(context, data) }
            )

            // Interactive FlexBox Portal Menu Hub (FlowRow Bento Menu)
            FlexBoxPortalMenuHub(
                data = data,
                activeSection = uiState.activeDrawerSection,
                isFlexBoxExpanded = uiState.isFlexBoxMenuMode,
                onToggleFlexBoxMode = onToggleFlexBoxMode,
                onJumpSection = onJumpSection,
                onOpenPresentation = onOpenPresentation,
                onPrintPdf = { ExecutivePdfExporter.printPdf(context, data) }
            )

            // Interactive Horizontal Unit Quick Filter Strip with Per-Unit Colorful Icons
            val unitScoreMap = remember(data.unitHighlights, data.avgIkm) {
                buildMap {
                    if (data.avgIkm > 0.0) put("ALL", data.avgIkm)
                    data.unitHighlights.forEach { put(it.unit, it.avgIkm) }
                }
            }
            UnitQuickFilterStrip(
                selectedUnit = uiState.selectedUnit,
                availableUnits = uiState.knownUnits,
                unitScores = unitScoreMap,
                onSelectUnit = onSelectUnit
            )

            // 4 Colorful Interactive KPI Cards
            Box(
                modifier = Modifier.onGloballyPositioned { coords ->
                    kpiY = coords.positionInParent().y.roundToInt()
                }
            ) {
                KpiScorecardGrid(
                    data = data,
                    onOpenKpiDetail = onOpenKpiDetail
                )
            }

            // Ringkasan Cerdas SISEKAR Card
            SekarInsightBanner(
                data = data,
                customHeroImageUrl = uiState.config.heroImageUrl,
                onOpenPresentation = { onOpenPresentation(PresentationTopic.EXECUTIVE) }
            )

            // Interactive Curiosity Discovery Carousel
            Box(
                modifier = Modifier.onGloballyPositioned { coords ->
                    discoveryY = coords.positionInParent().y.roundToInt()
                }
            ) {
                CuriositySpotlightCarousel(
                    data = data,
                    onOpenUnsurDetail = onOpenUnsurDetail,
                    onOpenKpiDetail = onOpenKpiDetail,
                    onOpenTrendDetail = onOpenTrendDetail,
                    onOpenPresentation = onOpenPresentation
                )
            }

            // Top 3 Excellence Cards
            Box(
                modifier = Modifier.onGloballyPositioned { coords ->
                    top3Y = coords.positionInParent().y.roundToInt()
                }
            ) {
                Top3HighlightsSection(
                    items = data.top3Highlights,
                    onClickItem = onOpenUnsurByCode
                )
            }

            // Interactive Search & Data Explorer Card
            Box(
                modifier = Modifier.onGloballyPositioned { coords ->
                    exploreY = coords.positionInParent().y.roundToInt()
                }
            ) {
                DataExplorerSearchCard(
                    data = data,
                    selectedUnit = uiState.selectedUnit,
                    onOpenUnsurDetail = onOpenUnsurDetail,
                    onSelectUnit = onSelectUnit,
                    onOpenPresentation = onOpenPresentation
                )
            }

            // Charts Grid (9 Unsur Bar/Radar + Trend Monthly/Weekly)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 760.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        UnsurChartCard(
                            data = data,
                            mode = uiState.unsurChartMode,
                            onSwitchMode = onSwitchUnsurChartMode,
                            onUnsurClick = onOpenUnsurDetail,
                            modifier = Modifier
                                .weight(1.25f)
                                .onGloballyPositioned { coords ->
                                    unsurChartY = coords.positionInParent().y.roundToInt()
                                }
                        )
                        TrendChartCard(
                            data = data,
                            mode = uiState.trendMode,
                            onSwitchMode = onSwitchTrendMode,
                            onPointClick = onOpenTrendDetail,
                            modifier = Modifier
                                .weight(0.95f)
                                .onGloballyPositioned { coords ->
                                    trendChartY = coords.positionInParent().y.roundToInt()
                                }
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        UnsurChartCard(
                            data = data,
                            mode = uiState.unsurChartMode,
                            onSwitchMode = onSwitchUnsurChartMode,
                            onUnsurClick = onOpenUnsurDetail,
                            modifier = Modifier.onGloballyPositioned { coords ->
                                unsurChartY = coords.positionInParent().y.roundToInt()
                            }
                        )
                        TrendChartCard(
                            data = data,
                            mode = uiState.trendMode,
                            onSwitchMode = onSwitchTrendMode,
                            onPointClick = onOpenTrendDetail,
                            modifier = Modifier.onGloballyPositioned { coords ->
                                trendChartY = coords.positionInParent().y.roundToInt()
                            }
                        )
                    }
                }
            }

            // Rincian 9 Unsur & Papan Peringkat Unit Layanan
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 760.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        UnsurBreakdownCard(
                            unsurs = data.unsurScores,
                            onUnsurClick = onOpenUnsurDetail,
                            modifier = Modifier.weight(1f)
                        )
                        UnitLeaderboardCard(
                            units = data.unitHighlights,
                            selectedUnit = uiState.selectedUnit,
                            onSelectUnit = onSelectUnit,
                            modifier = Modifier
                                .weight(1f)
                                .onGloballyPositioned { coords ->
                                    leaderboardY = coords.positionInParent().y.roundToInt()
                                }
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        UnsurBreakdownCard(
                            unsurs = data.unsurScores,
                            onUnsurClick = onOpenUnsurDetail
                        )
                        UnitLeaderboardCard(
                            units = data.unitHighlights,
                            selectedUnit = uiState.selectedUnit,
                            onSelectUnit = onSelectUnit,
                            modifier = Modifier.onGloballyPositioned { coords ->
                                leaderboardY = coords.positionInParent().y.roundToInt()
                            }
                        )
                    }
                }
            }

            // Portal Visitor Analytics Section (Web & Android)
            Box(
                modifier = Modifier.onGloballyPositioned { coords ->
                    visitorAnalyticsY = coords.positionInParent().y.roundToInt()
                }
            ) {
                PortalVisitorAnalyticsCard(
                    analytics = data.visitorAnalytics,
                    isRefreshing = uiState.isRefreshingAnalytics,
                    onRefreshAnalytics = onRefreshVisitorAnalytics,
                    onSelectUnit = onSelectUnit
                )
            }

            // Official Zero PII Footer
            DashboardFooter(
                shieldLabel = uiState.securityPosture.shieldLevelLabel,
                onOpenSecurityCenter = onOpenSecurityCenter
            )
        }
    }
}

@Composable
private fun DashboardTopBar(
    selectedUnit: String,
    availableUnits: List<String>,
    isLoading: Boolean,
    onOpenDrawer: () -> Unit,
    onSelectUnit: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenSecurityCenter: () -> Unit,
    onSharePdf: () -> Unit
) {
    var unitMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = Navy850,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, Gold500.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .testTag("dashboard_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Buka panel menu samping",
                            tint = Gold400
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color.White)
                            .border(1.5.dp, Gold500, RoundedCornerShape(11.dp))
                            .padding(3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = PortalConnectionConfig.RSUD_LOGO_URL,
                            contentDescription = "Logo RSUD Aeramo",
                            fallback = painterResource(id = R.drawable.ic_rsud_aeramo_badge),
                            error = painterResource(id = R.drawable.ic_rsud_aeramo_badge),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "RSUD Aeramo",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Surface(
                                color = Emerald500.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, Emerald300.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "NAGEKEO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Emerald300,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Portal Transparansi & Executive Dashboard",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFCBD5E1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onOpenSecurityCenter,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("dashboard_security_button")
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = "Pusat Keamanan Siber", tint = Emerald300)
                    }
                    IconButton(onClick = onRefresh, modifier = Modifier.size(42.dp)) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Emerald300, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Segarkan data", tint = Color.White)
                        }
                    }
                    IconButton(onClick = onSharePdf, modifier = Modifier.size(42.dp)) {
                        Icon(Icons.Rounded.Share, contentDescription = "Bagikan PDF", tint = Gold400)
                    }
                }
            }

            // Unit Filter Pill Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Navy900.copy(alpha = 0.65f))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Surface(
                    color = Navy800,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { unitMenuExpanded = true }
                        .testTag("unit_filter_selector")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Business, contentDescription = null, tint = Gold400, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (selectedUnit == "ALL") "Filter: Semua Unit Layanan" else "Unit: $selectedUnit",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Pilih unit", tint = Gold400)
                    }
                }

                DropdownMenu(
                    expanded = unitMenuExpanded,
                    onDismissRequest = { unitMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Semua Unit Layanan", fontWeight = FontWeight.Bold) },
                        onClick = {
                            unitMenuExpanded = false
                            onSelectUnit("ALL")
                        }
                    )
                    availableUnits.forEach { unit ->
                        DropdownMenuItem(
                            text = { Text(unit) },
                            onClick = {
                                unitMenuExpanded = false
                                onSelectUnit(unit)
                            }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Gold500.copy(alpha = 0.6f))
            )
        }
    }
}

@Composable
private fun DashboardHeroSection(
    data: PublicShowcaseData,
    customHeroImageUrl: String,
    onOpenPresentation: (PresentationTopic) -> Unit,
    onOpenIkmDetail: () -> Unit,
    onPrintPdf: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "hero_floats")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    val scopeName = if (data.unitFilter == "ALL") "Semua Unit" else data.unitFilter
    val ikmText = if (data.totalResponden > 0) String.format(Locale("id", "ID"), "%.2f", data.avgIkm) else "--"
    val respText = NumberFormat.getIntegerInstance(Locale("id", "ID")).format(data.totalResponden)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Navy900, Navy850, Navy800)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Gold500.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.22f),
                        radius = size.maxDimension * 0.38f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.22f),
                    radius = size.maxDimension * 0.38f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Emerald500.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.85f),
                        radius = size.maxDimension * 0.40f
                    ),
                    center = Offset(size.width * 0.14f, size.height * 0.85f),
                    radius = size.maxDimension * 0.40f
                )
            }
            .padding(20.dp)
    ) {
        val floatAnchors = listOf(
            Offset(0.72f, 0.08f),
            Offset(0.88f, 0.54f),
            Offset(0.54f, 0.12f),
            Offset(0.87f, 0.80f),
            Offset(0.60f, 0.72f),
            Offset(0.32f, 0.06f),
            Offset(0.08f, 0.24f),
            Offset(0.42f, 0.36f),
            Offset(0.14f, 0.82f),
            Offset(0.76f, 0.32f)
        )
        val floatSpecs = SisekarJewelIcons.heroFloatingDecorations

        BoxWithConstraints(modifier = Modifier.matchParentSize()) {
            val w = constraints.maxWidth.toFloat()
            val h = constraints.maxHeight.toFloat()
            floatSpecs.forEachIndexed { idx, spec ->
                val anchor = floatAnchors.getOrElse(idx) { Offset(0.5f, 0.5f) }
                val dx = (if (idx % 2 == 0) 14f else -14f) * drift
                val dy = (if (idx % 3 == 0) -16f else 12f) * drift
                val rot = (if (idx % 2 == 0) 12f else -12f) * drift
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset((w * anchor.x + dx).roundToInt(), (h * anchor.y + dy).roundToInt())
                        }
                        .rotate(rot)
                        .alpha(0.28f)
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(spec.containerBg)
                        .border(1.dp, spec.borderGlow.copy(alpha = 0.52f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(spec.icon, contentDescription = null, tint = spec.tint, modifier = Modifier.size(21.dp))
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Surface(
                color = Emerald500.copy(alpha = 0.2f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Emerald300.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Emerald300))
                    Text(
                        text = "DATA AGREGAT REAL-TIME • PERMENPAN-RB NO. 14/2017",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA7F3D0)
                    )
                }
            }

            Text(
                text = "RSUD Aeramo: Kebanggaan Masyarakat Nagekeo — Melayani dengan Hati, Terukur dengan Data",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )

            Text(
                text = "Dasbor keterbukaan kinerja RSUD Aeramo bagi Pimpinan Daerah, DPRD, dan masyarakat Nagekeo. Ketuk grafik, kartu KPI, atau presenter untuk memutar paparan analisis & promosi interaktif.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE2E8F0)
            )

            // Scorecard + Full-Fit Orange-Vest Presenter
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 560.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeroScoreCard(
                            scopeName = scopeName,
                            ikmText = ikmText,
                            mutuGrade = data.mutuGrade,
                            mutuLabel = data.mutuLabel,
                            respText = respText,
                            lastUpdated = data.lastUpdated,
                            onClick = onOpenIkmDetail,
                            modifier = Modifier.weight(1f)
                        )
                        HeroPresenterCard(
                            customHeroImageUrl = customHeroImageUrl,
                            onClick = { onOpenPresentation(PresentationTopic.EXECUTIVE) },
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HeroScoreCard(
                            scopeName = scopeName,
                            ikmText = ikmText,
                            mutuGrade = data.mutuGrade,
                            mutuLabel = data.mutuLabel,
                            respText = respText,
                            lastUpdated = data.lastUpdated,
                            onClick = onOpenIkmDetail,
                            modifier = Modifier.fillMaxWidth()
                        )
                        HeroPresenterCard(
                            customHeroImageUrl = customHeroImageUrl,
                            onClick = { onOpenPresentation(PresentationTopic.EXECUTIVE) },
                            modifier = Modifier
                                .widthIn(max = 260.dp)
                                .fillMaxWidth(0.78f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onOpenPresentation(PresentationTopic.PROMO) },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_play_presentation_button")
                ) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Putar Promosi", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }

                Button(
                    onClick = onPrintPdf,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Navy900),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_print_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cetak PDF", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun HeroScoreCard(
    scopeName: String,
    ikmText: String,
    mutuGrade: String,
    mutuLabel: String,
    respText: String,
    lastUpdated: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.09f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Gold500.copy(alpha = 0.45f)),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "SKOR IKM • $scopeName".uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Gold400,
                textAlign = TextAlign.Center
            )
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = ikmText,
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White
                )
                Text(
                    text = "/100",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Surface(
                color = Emerald500.copy(alpha = 0.25f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Emerald300.copy(alpha = 0.4f))
            ) {
                Text(
                    text = "MUTU $mutuGrade (${mutuLabel.uppercase()})",
                    style = MaterialTheme.typography.labelSmall,
                    color = Emerald300,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Text(
                text = "$respText Responden Terverifikasi",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Update: $lastUpdated",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HeroPresenterCard(
    customHeroImageUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val resolvedUrl = SisekarNetworkClient.normalizeDriveImageUrl(customHeroImageUrl)

    // Exact 9:16 portrait fit on matched studio navy background so shoes, vest, laptop & head fit completely
    Box(
        modifier = modifier
            .aspectRatio(9f / 15f)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF283B57))
            .border(1.5.dp, Gold500.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("hero_presenter_card"),
        contentAlignment = Alignment.Center
    ) {
        if (resolvedUrl.isNotEmpty()) {
            AsyncImage(
                model = resolvedUrl,
                contentDescription = "Klik untuk Video Analisis SISEKAR",
                fallback = painterResource(id = R.drawable.img_hero_presenter),
                error = painterResource(id = R.drawable.img_hero_presenter),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_hero_presenter),
                contentDescription = "Klik untuk Video Analisis SISEKAR",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Transparent, Navy900.copy(alpha = 0.72f))
                    )
                )
        )

        Surface(
            color = Navy900.copy(alpha = 0.90f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Gold500.copy(alpha = 0.78f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Movie, contentDescription = null, tint = Gold400, modifier = Modifier.size(16.dp))
                Text(
                    text = "Klik: Video Analisis & Promosi",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun KpiScorecardGrid(
    data: PublicShowcaseData,
    onOpenKpiDetail: (String) -> Unit
) {
    val ikmVal = if (data.totalResponden > 0) String.format(Locale("id", "ID"), "%.2f", data.avgIkm) else "--"
    val kepuasanVal = if (data.totalResponden > 0) "${data.kepuasanRate.toInt()}%" else "--%"
    val keramahanVal = if (data.totalResponden > 0) "${data.keramahanRate.toInt()}%" else "--%"
    val topUnitName = data.topUnit?.unit ?: "-"
    val topUnitSub = data.topUnit?.let {
        "IKM ${String.format(Locale("id", "ID"), "%.2f", it.avgIkm)} (${it.responden} resp)"
    } ?: "Belum ada pemeringkatan"

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 680.dp
        if (isWide) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiCard("INDEKS KEPUASAN (IKM)", ikmVal, "Mutu ${data.mutuGrade} • ${data.mutuLabel}", SisekarJewelIcons.kpiIkm, JewelIndigo, { onOpenKpiDetail("ikm") }, Modifier.weight(1f))
                KpiCard("KEPUASAN PASIEN", kepuasanVal, "Puas & Sangat Puas", SisekarJewelIcons.kpiKepuasan, Emerald600, { onOpenKpiDetail("kepuasan") }, Modifier.weight(1f))
                KpiCard("UNIT FAVORIT", topUnitName, topUnitSub, SisekarJewelIcons.kpiTopUnit, Gold500, { onOpenKpiDetail("topUnit") }, Modifier.weight(1f))
                KpiCard("KERAMAHAN STAF", keramahanVal, "Sikap & Empati Medis", SisekarJewelIcons.kpiKeramahan, JewelRose, { onOpenKpiDetail("keramahan") }, Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard("IKM GABUNGAN", ikmVal, "Mutu ${data.mutuGrade} • ${data.mutuLabel}", SisekarJewelIcons.kpiIkm, JewelIndigo, { onOpenKpiDetail("ikm") }, Modifier.weight(1f))
                    KpiCard("KEPUASAN", kepuasanVal, "Puas & Sangat Puas", SisekarJewelIcons.kpiKepuasan, Emerald600, { onOpenKpiDetail("kepuasan") }, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard("UNIT FAVORIT", topUnitName, topUnitSub, SisekarJewelIcons.kpiTopUnit, Gold500, { onOpenKpiDetail("topUnit") }, Modifier.weight(1f))
                    KpiCard("KERAMAHAN", keramahanVal, "Sikap & Empati Medis", SisekarJewelIcons.kpiKeramahan, JewelRose, { onOpenKpiDetail("keramahan") }, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    iconSpec: JewelIconSpec,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Icon(
                imageVector = iconSpec.icon,
                contentDescription = null,
                tint = accentColor.copy(alpha = 0.07f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 12.dp, y = 10.dp)
                    .size(72.dp)
            )
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(accentColor, iconSpec.borderGlow)
                            )
                        )
                )
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        ColorfulIconBadge(spec = iconSpec, boxSize = 36.dp, iconSize = 18.dp, cornerRadius = 11.dp)
                    }
                    Text(
                        text = value,
                        style = if (value.length > 8) MaterialTheme.typography.titleLarge else MaterialTheme.typography.displayMedium,
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Detail",
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SekarInsightBanner(
    data: PublicShowcaseData,
    customHeroImageUrl: String,
    onOpenPresentation: () -> Unit
) {
    val resolvedUrl = SisekarNetworkClient.normalizeDriveImageUrl(customHeroImageUrl)

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.25f)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(148.dp)
                    .background(Emerald600)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color.White, EmeraldSoft.copy(alpha = 0.28f), GoldSoft.copy(alpha = 0.25f))
                        )
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 60.dp, height = 90.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(2.dp, Gold500, RoundedCornerShape(14.dp))
                            .background(Color(0xFF283B57))
                    ) {
                        if (resolvedUrl.isNotEmpty()) {
                            AsyncImage(
                                model = resolvedUrl,
                                contentDescription = "Presenter SISEKAR",
                                fallback = painterResource(id = R.drawable.img_hero_presenter),
                                error = painterResource(id = R.drawable.img_hero_presenter),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_presenter),
                                contentDescription = "Presenter SISEKAR",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "RINGKASAN CERDAS SISEKAR UNTUK NAGEKEO",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald700,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = data.sekarInsight,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary
                        )
                    }
                }

                Button(
                    onClick = onOpenPresentation,
                    colors = ButtonDefaults.buttonColors(containerColor = Navy850, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = Gold400, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Putar Presentasi Analisis", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun Top3HighlightsSection(
    items: List<TopHighlight>,
    onClickItem: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column {
            Text("Keunggulan Utama Berdasarkan Suara Pasien", style = MaterialTheme.typography.headlineMedium, color = Navy850)
            Text("Ketuk salah satu kartu untuk melihat rincian evaluasi indikator", style = MaterialTheme.typography.bodySmall, color = InkMuted)
        }

        if (items.isEmpty()) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Belum ada data survei terverifikasi pada unit ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            val palettes = listOf(
                Triple(Emerald600, EmeraldSoft, "Keunggulan #1"),
                Triple(Gold500, GoldSoft, "Keunggulan #2"),
                Triple(JewelSky, JewelSkySoft, "Keunggulan #3")
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.forEachIndexed { idx, item ->
                    val (accent, badgeBg, label) = palettes.getOrElse(idx) { palettes.last() }
                    val iconSpec = SisekarJewelIcons.forUnsurCode(item.code)

                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, SlateBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onClickItem(item.code) }
                    ) {
                        Column {
                            Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(accent))
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ColorfulIconBadge(spec = iconSpec, boxSize = 44.dp, iconSize = 22.dp)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Surface(color = badgeBg, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "$label • ${item.code}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(item.publicLabel, style = MaterialTheme.typography.titleMedium, color = Navy850)
                                    Text(
                                        text = "${item.satisfiedPct.toInt()}% pasien mengapresiasi aspek ini (Skor ${String.format(Locale("id", "ID"), "%.2f", item.avgScore)} / 4.00)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                                Text(
                                    text = "${item.satisfiedPct.toInt()}%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = accent,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UnsurChartCard(
    data: PublicShowcaseData,
    mode: UnsurChartMode,
    onSwitchMode: (UnsurChartMode) -> Unit,
    onUnsurClick: (UnsurScore) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Kinerja 9 Unsur Pelayanan Publik", style = MaterialTheme.typography.headlineMedium, color = Navy850)
                    Text("Ketuk batang atau titik radar untuk detail", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }
                SegmentedSwitch(
                    leftLabel = "Batang",
                    rightLabel = "Radar",
                    isLeftSelected = mode == UnsurChartMode.BAR,
                    onSelectLeft = { onSwitchMode(UnsurChartMode.BAR) },
                    onSelectRight = { onSwitchMode(UnsurChartMode.RADAR) }
                )
            }

            if (mode == UnsurChartMode.BAR) {
                UnsurBarChartList(unsurs = data.unsurScores, onUnsurClick = onUnsurClick)
            } else {
                UnsurRadarChart(unsurs = data.unsurScores, onUnsurClick = onUnsurClick)
            }
        }
    }
}

@Composable
private fun TrendChartCard(
    data: PublicShowcaseData,
    mode: TrendMode,
    onSwitchMode: (TrendMode) -> Unit,
    onPointClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Tren Peningkatan Mutu", style = MaterialTheme.typography.headlineMedium, color = Navy850)
                    Text("Ketuk titik periode untuk perbandingan", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }
                SegmentedSwitch(
                    leftLabel = "Bulanan",
                    rightLabel = "Mingguan",
                    isLeftSelected = mode == TrendMode.MONTHLY,
                    onSelectLeft = { onSwitchMode(TrendMode.MONTHLY) },
                    onSelectRight = { onSwitchMode(TrendMode.WEEKLY) }
                )
            }

            val points = if (mode == TrendMode.MONTHLY) data.trendMonthly else data.trendWeekly
            TrendAreaChart(points = points, onPointClick = onPointClick)
        }
    }
}

@Composable
private fun UnsurBreakdownCard(
    unsurs: List<UnsurScore>,
    onUnsurClick: (UnsurScore) -> Unit,
    modifier: Modifier = Modifier
) {
    var sortMode by remember { mutableIntStateOf(0) } // 0 = Kode U1-U9, 1 = Tertinggi, 2 = Perlu Fokus
    val displayedUnsurs = remember(unsurs, sortMode) {
        when (sortMode) {
            1 -> unsurs.sortedByDescending { it.ikmScore }
            2 -> unsurs.sortedBy { it.ikmScore }
            else -> unsurs
        }
    }
    val bestCode = remember(unsurs) { unsurs.maxByOrNull { it.ikmScore }?.code }
    val lowestCode = remember(unsurs) { unsurs.minByOrNull { it.ikmScore }?.code }

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Rincian Indikator 9 Unsur Pelayanan", style = MaterialTheme.typography.headlineMedium, color = Navy850)
            Text("Setiap unsur memiliki ikon warna tersendiri — urutkan atau ketuk untuk rincian mutu", style = MaterialTheme.typography.bodySmall, color = InkMuted)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Urutan U1–U9", "Skor Tertinggi", "Perlu Fokus").forEachIndexed { idx, label ->
                    val selected = sortMode == idx
                    Surface(
                        color = if (selected) Navy850 else SlateMuted,
                        shape = RoundedCornerShape(99.dp),
                        border = BorderStroke(1.dp, if (selected) Navy850 else SlateBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .clickable { sortMode = idx }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.White else InkSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (displayedUnsurs.isEmpty()) {
                Text("Belum ada skor unsur layanan.", style = MaterialTheme.typography.bodySmall, color = InkMuted)
            } else {
                displayedUnsurs.forEach { unsur ->
                    val spec = SisekarJewelIcons.forUnsurCode(unsur.code)
                    val isBest = unsur.code == bestCode && unsurs.size > 1
                    val isLowest = unsur.code == lowestCode && unsurs.size > 1 && bestCode != lowestCode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isBest) EmeraldSoft.copy(alpha = 0.25f) else SlateMuted.copy(alpha = 0.55f))
                            .border(
                                width = if (isBest) 1.5.dp else 1.dp,
                                color = if (isBest) Emerald600.copy(alpha = 0.45f) else SlateBorder,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onUnsurClick(unsur) }
                            .padding(11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ColorfulIconBadge(spec = spec, boxSize = 38.dp, iconSize = 19.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${unsur.code} • ${unsur.publicLabel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Navy850,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isBest) {
                                    Icon(Icons.Rounded.EmojiEvents, contentDescription = "Tertinggi", tint = JewelAmber, modifier = Modifier.size(14.dp))
                                } else if (isLowest) {
                                    Icon(Icons.Rounded.Flag, contentDescription = "Prioritas", tint = JewelOrangeGlow, modifier = Modifier.size(14.dp))
                                }
                            }
                            Text(
                                text = unsur.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = String.format(Locale("id", "ID"), "%.2f", unsur.avgScore),
                                style = MaterialTheme.typography.titleMedium,
                                color = spec.tint,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "IKM ${String.format(Locale("id", "ID"), "%.1f", unsur.ikmScore)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitLeaderboardCard(
    units: List<UnitHighlight>,
    selectedUnit: String,
    onSelectUnit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Apresiasi Unit Layanan Terbaik", style = MaterialTheme.typography.headlineMedium, color = Navy850)
                    Text("Ketuk unit untuk memfilter scorecard secara spesifik", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }
                Surface(
                    color = GoldSoft,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Gold500.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Peringkat IKM",
                        style = MaterialTheme.typography.labelSmall,
                        color = JewelAmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (units.isEmpty()) {
                Text("Belum ada unit layanan yang tercatat.", style = MaterialTheme.typography.bodySmall, color = InkMuted)
            } else {
                units.forEachIndexed { idx, unit ->
                    val isSelected = selectedUnit == unit.unit
                    val rankBg = when (idx) {
                        0 -> Gold500
                        1 -> Color(0xFFCBD5E1)
                        2 -> Color(0xFFFDE68A)
                        else -> SlateMuted
                    }
                    val rankTint = when (idx) {
                        0 -> Navy900
                        2 -> JewelAmber
                        else -> Navy850
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) EmeraldSoft.copy(alpha = 0.5f) else Color.White)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) Emerald600 else SlateBorder,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectUnit(unit.unit) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(rankBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = rankTint,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        ColorfulIconBadge(
                            spec = SisekarJewelIcons.forUnitName(unit.unit),
                            boxSize = 36.dp,
                            iconSize = 18.dp,
                            cornerRadius = 11.dp
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = unit.unit,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Navy850,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${unit.responden} responden • Kepuasan ${unit.kepuasanRate.toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = String.format(Locale("id", "ID"), "%.2f", unit.avgIkm),
                                style = MaterialTheme.typography.titleMedium,
                                color = Emerald700,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Surface(
                                color = Navy850.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "Mutu ${unit.mutuGrade}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Navy850,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentedSwitch(
    leftLabel: String,
    rightLabel: String,
    isLeftSelected: Boolean,
    onSelectLeft: () -> Unit,
    onSelectRight: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SlateMuted)
            .border(1.dp, SlateBorder, RoundedCornerShape(12.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(9.dp))
                .background(if (isLeftSelected) Navy850 else Color.Transparent)
                .clickable(onClick = onSelectLeft)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = leftLabel,
                style = MaterialTheme.typography.labelMedium,
                color = if (isLeftSelected) Color.White else InkSecondary
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(9.dp))
                .background(if (!isLeftSelected) Navy850 else Color.Transparent)
                .clickable(onClick = onSelectRight)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = rightLabel,
                style = MaterialTheme.typography.labelMedium,
                color = if (!isLeftSelected) Color.White else InkSecondary
            )
        }
    }
}

@Composable
private fun DashboardFooter(
    shieldLabel: String,
    onOpenSecurityCenter: () -> Unit
) {
    Surface(
        color = Navy850,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Gold500.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenSecurityCenter)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = "Zero PII", tint = Emerald300, modifier = Modifier.size(18.dp))
                Text(
                    text = "$shieldLabel • Jaminan Privasi Mutlak (Zero PII): Ketuk untuk detail proteksi siber RSUD Aeramo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE2E8F0)
                )
            }
            Text(
                text = "© RSUD Aeramo • Kabupaten Nagekeo",
                style = MaterialTheme.typography.labelMedium,
                color = Gold200
            )
            Surface(
                color = Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(99.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
            ) {
                Text(
                    text = "copyrightby/@6⭐🇮🇩#G-drive*G-spreadsheet@G-AppsScript#Tech#",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }
    }
}
