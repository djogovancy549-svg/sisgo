package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PortalVisitorAnalytics
import com.example.data.model.PresentationTopic
import com.example.data.model.PublicShowcaseData
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JewelAmber
import com.example.ui.theme.JewelIndigo
import com.example.ui.theme.JewelIndigoGlow
import com.example.ui.theme.JewelIndigoSoft
import com.example.ui.theme.JewelOrange
import com.example.ui.theme.JewelOrangeGlow
import com.example.ui.theme.JewelOrangeSoft
import com.example.ui.theme.JewelPink
import com.example.ui.theme.JewelPinkGlow
import com.example.ui.theme.JewelPinkSoft
import com.example.ui.theme.JewelRose
import com.example.ui.theme.JewelRoseGlow
import com.example.ui.theme.JewelRoseSoft
import com.example.ui.theme.JewelSky
import com.example.ui.theme.JewelSkyGlow
import com.example.ui.theme.JewelSkySoft
import com.example.ui.theme.JewelTeal
import com.example.ui.theme.JewelTealGlow
import com.example.ui.theme.JewelTealSoft
import com.example.ui.theme.JewelViolet
import com.example.ui.theme.JewelVioletGlow
import com.example.ui.theme.JewelVioletSoft
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy850
import com.example.ui.theme.Navy900
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted
import com.example.ui.viewmodel.DashboardSection
import java.text.NumberFormat
import java.util.Locale

private data class FlexMenuTileSpec(
    val title: String,
    val badge: String,
    val iconSpec: JewelIconSpec,
    val spanWeight: Float,
    val section: DashboardSection?,
    val testTag: String,
    val onClick: () -> Unit
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlexBoxPortalMenuHub(
    data: PublicShowcaseData,
    activeSection: DashboardSection,
    isFlexBoxExpanded: Boolean,
    onToggleFlexBoxMode: (Boolean) -> Unit,
    onJumpSection: (DashboardSection) -> Unit,
    onOpenPresentation: (PresentationTopic) -> Unit,
    onPrintPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visitors = data.visitorAnalytics
    val visitorBadge = when {
        visitors.totalVisits > 0 -> "${visitors.totalVisits} Kunjungan"
        visitors.localAndroidSessions > 0 -> "${visitors.localAndroidSessions} Sesi Android"
        else -> "Web & Android"
    }
    val ikmBadge = if (data.totalResponden > 0) {
        "IKM ${String.format(Locale("id", "ID"), "%.1f", data.avgIkm)}"
    } else "Scorecard"

    val menuTiles = remember(data, activeSection) {
        listOf(
            FlexMenuTileSpec(
                title = "Analitik Pengunjung",
                badge = visitorBadge,
                iconSpec = JewelIconSpec(Icons.Rounded.Groups, Emerald600, EmeraldSoft, Emerald300, "Analitik Pengunjung"),
                spanWeight = 1.4f,
                section = DashboardSection.VISITOR_ANALYTICS,
                testTag = "flex_menu_visitor_analytics",
                onClick = { onJumpSection(DashboardSection.VISITOR_ANALYTICS) }
            ),
            FlexMenuTileSpec(
                title = "Ringkasan KPI",
                badge = ikmBadge,
                iconSpec = JewelIconSpec(Icons.Rounded.Dashboard, JewelIndigo, JewelIndigoSoft, JewelIndigoGlow, "KPI"),
                spanWeight = 1f,
                section = DashboardSection.KPI,
                testTag = "flex_menu_kpi",
                onClick = { onJumpSection(DashboardSection.KPI) }
            ),
            FlexMenuTileSpec(
                title = "Fakta Menarik",
                badge = "${data.top3Highlights.size} Sorotan",
                iconSpec = JewelIconSpec(Icons.Rounded.Lightbulb, JewelAmber, GoldSoft, Gold400, "Fakta"),
                spanWeight = 1f,
                section = DashboardSection.DISCOVERY,
                testTag = "flex_menu_discovery",
                onClick = { onJumpSection(DashboardSection.DISCOVERY) }
            ),
            FlexMenuTileSpec(
                title = "Cari & Eksplorasi",
                badge = "U1–U9 & Poli",
                iconSpec = JewelIconSpec(Icons.Rounded.Search, JewelSky, JewelSkySoft, JewelSkyGlow, "Cari"),
                spanWeight = 1f,
                section = DashboardSection.EXPLORE,
                testTag = "flex_menu_explore",
                onClick = { onJumpSection(DashboardSection.EXPLORE) }
            ),
            FlexMenuTileSpec(
                title = "Grafik 9 Unsur",
                badge = "Batang / Radar",
                iconSpec = JewelIconSpec(Icons.Rounded.BarChart, JewelViolet, JewelVioletSoft, JewelVioletGlow, "9 Unsur"),
                spanWeight = 1.2f,
                section = DashboardSection.UNSUR_CHART,
                testTag = "flex_menu_unsur",
                onClick = { onJumpSection(DashboardSection.UNSUR_CHART) }
            ),
            FlexMenuTileSpec(
                title = "Tren Mutu",
                badge = "Bulan & Minggu",
                iconSpec = JewelIconSpec(Icons.Rounded.ShowChart, JewelTeal, JewelTealSoft, JewelTealGlow, "Tren"),
                spanWeight = 1f,
                section = DashboardSection.TREND_CHART,
                testTag = "flex_menu_trend",
                onClick = { onJumpSection(DashboardSection.TREND_CHART) }
            ),
            FlexMenuTileSpec(
                title = "Peringkat Unit",
                badge = "${data.unitHighlights.size} Unit",
                iconSpec = JewelIconSpec(Icons.Rounded.EmojiEvents, JewelOrange, JewelOrangeSoft, JewelOrangeGlow, "Peringkat"),
                spanWeight = 1f,
                section = DashboardSection.LEADERBOARD,
                testTag = "flex_menu_leaderboard",
                onClick = { onJumpSection(DashboardSection.LEADERBOARD) }
            ),
            FlexMenuTileSpec(
                title = "Presentasi Suara",
                badge = "Narator AI",
                iconSpec = JewelIconSpec(Icons.Rounded.Insights, JewelRose, JewelRoseSoft, JewelRoseGlow, "Presentasi"),
                spanWeight = 1.1f,
                section = null,
                testTag = "flex_menu_presentation",
                onClick = { onOpenPresentation(PresentationTopic.EXECUTIVE) }
            ),
            FlexMenuTileSpec(
                title = "Cetak PDF A4",
                badge = "Laporan",
                iconSpec = JewelIconSpec(Icons.Rounded.Print, JewelPink, JewelPinkSoft, JewelPinkGlow, "Cetak PDF"),
                spanWeight = 1f,
                section = null,
                testTag = "flex_menu_pdf",
                onClick = onPrintPdf
            )
        )
    }

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, JewelIndigo.copy(alpha = 0.22f)),
        shadowElevation = 3.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF8FAFF), Color.White)
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ColorfulIconBadge(
                        spec = JewelIconSpec(
                            Icons.Rounded.GridView,
                            JewelIndigo,
                            JewelIndigoSoft,
                            JewelIndigoGlow,
                            "Menu FlexBox"
                        ),
                        boxSize = 36.dp,
                        iconSize = 18.dp,
                        cornerRadius = 11.dp,
                        pulseGlow = true
                    )
                    Column {
                        Text(
                            text = "Menu Cepat FlexBox Portal",
                            style = MaterialTheme.typography.titleMedium,
                            color = Navy850,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Ketuk kotak menu untuk melompat langsung ke data",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = if (isFlexBoxExpanded) Navy850 else SlateMuted,
                    shape = RoundedCornerShape(99.dp),
                    border = BorderStroke(1.dp, if (isFlexBoxExpanded) Gold500.copy(alpha = 0.6f) else SlateBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .clickable { onToggleFlexBoxMode(!isFlexBoxExpanded) }
                        .testTag("flexbox_hub_toggle")
                ) {
                    Text(
                        text = if (isFlexBoxExpanded) "Mode FlexBox" else "Tampilkan",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isFlexBoxExpanded) Gold400 else InkSecondary,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = isFlexBoxExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    maxItemsInEachRow = 3
                ) {
                    menuTiles.forEach { tile ->
                        val isActive = tile.section != null && tile.section == activeSection
                        Surface(
                            color = if (isActive) Navy850 else tile.iconSpec.containerBg.copy(alpha = 0.42f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                width = if (isActive) 1.5.dp else 1.dp,
                                color = if (isActive) Gold500 else tile.iconSpec.tint.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier
                                .weight(tile.spanWeight)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = tile.onClick)
                                .testTag(tile.testTag)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Icon(
                                    imageVector = tile.iconSpec.icon,
                                    contentDescription = null,
                                    tint = (if (isActive) Gold400 else tile.iconSpec.tint).copy(alpha = 0.08f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 8.dp, y = 8.dp)
                                        .size(44.dp)
                                )
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ColorfulIconBadge(
                                            spec = tile.iconSpec,
                                            boxSize = 30.dp,
                                            iconSize = 16.dp,
                                            cornerRadius = 9.dp,
                                            darkGlassStyle = isActive
                                        )
                                        Surface(
                                            color = if (isActive) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.85f),
                                            shape = RoundedCornerShape(99.dp)
                                        ) {
                                            Text(
                                                text = tile.badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isActive) Gold400 else tile.iconSpec.tint,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = tile.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isActive) Color.White else Navy850,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PortalVisitorAnalyticsCard(
    analytics: PortalVisitorAnalytics,
    isRefreshing: Boolean,
    onRefreshAnalytics: () -> Unit,
    onSelectUnit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale("id", "ID")) }
    val hasServerCounts = analytics.isServerSynced && (
        analytics.totalVisits > 0 ||
            analytics.webVisits > 0 ||
            analytics.androidVisits > 0 ||
            analytics.todayVisits > 0
        )

    val displayedTotal = if (hasServerCounts) analytics.totalVisits else analytics.localAndroidSessions
    val displayedAndroid = if (hasServerCounts) {
        maxOf(analytics.androidVisits, if (analytics.androidVisits == 0 && analytics.androidVisitLoggedOnServer) analytics.localAndroidSessions else analytics.androidVisits)
    } else {
        analytics.localAndroidSessions
    }
    val displayedWeb = analytics.webVisits
    val platformSum = (displayedWeb + displayedAndroid).coerceAtLeast(1)
    val webPct = ((displayedWeb.toFloat() / platformSum.toFloat()) * 100f).toInt().coerceIn(0, 100)
    val androidPct = if (displayedWeb + displayedAndroid > 0) (100 - webPct).coerceIn(0, 100) else 100

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.28f)),
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("visitor_analytics_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(colors = listOf(Navy900, Navy850, Navy800))
                    )
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            ColorfulIconBadge(
                                spec = JewelIconSpec(
                                    Icons.Rounded.Groups,
                                    Emerald300,
                                    Color(0x4410B981),
                                    Emerald300,
                                    "Analitik Pengunjung"
                                ),
                                boxSize = 40.dp,
                                iconSize = 20.dp,
                                darkGlassStyle = true,
                                pulseGlow = true
                            )
                            Column {
                                Text(
                                    text = "ANALITIK PENGUNJUNG PORTAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Gold400,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Akses Web & Aplikasi Android",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Emerald300.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !isRefreshing, onClick = onRefreshAnalytics)
                                .testTag("refresh_visitor_analytics_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isRefreshing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        color = Emerald300,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Segarkan analitik pengunjung",
                                        tint = Emerald300,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = "Segarkan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Emerald300)
                        )
                        Text(
                            text = if (hasServerCounts) {
                                "Telemetri gabungan server aktif • Sesi Android perangkat ini tercatat (${analytics.localAndroidSessions}x)"
                            } else {
                                "Aplikasi Android terhubung ke deploy terbaru • Sesi perangkat ini: ${analytics.localAndroidSessions}x kunjungan"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // FlexBox 2x2 Visitor Metrics Grid
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    maxItemsInEachRow = 2
                ) {
                    VisitorMetricBox(
                        label = if (hasServerCounts) "TOTAL KUNJUNGAN" else "SESI ANDROID LOKAL",
                        value = numFmt.format(displayedTotal),
                        subtitle = if (hasServerCounts) "Web + Android" else "Perangkat ini",
                        spec = JewelIconSpec(Icons.Rounded.Groups, JewelIndigo, JewelIndigoSoft, JewelIndigoGlow, "Total"),
                        modifier = Modifier.weight(1f)
                    )
                    VisitorMetricBox(
                        label = "HARI INI",
                        value = if (hasServerCounts) numFmt.format(analytics.todayVisits) else "${analytics.localAndroidSessions}",
                        subtitle = if (hasServerCounts) "Kunjungan harian" else "Sesi aktif",
                        spec = JewelIconSpec(Icons.Rounded.AutoAwesome, JewelAmber, GoldSoft, Gold400, "Hari Ini"),
                        modifier = Modifier.weight(1f)
                    )
                    VisitorMetricBox(
                        label = "PORTAL WEB",
                        value = if (hasServerCounts) numFmt.format(displayedWeb) else "--",
                        subtitle = if (hasServerCounts) "$webPct% trafik portal" else "Menunggu rekap web",
                        spec = JewelIconSpec(Icons.Rounded.Language, JewelSky, JewelSkySoft, JewelSkyGlow, "Web"),
                        modifier = Modifier.weight(1f)
                    )
                    VisitorMetricBox(
                        label = "APLIKASI ANDROID",
                        value = numFmt.format(displayedAndroid),
                        subtitle = "$androidPct% akses mobile",
                        spec = JewelIconSpec(Icons.Rounded.PhoneAndroid, Emerald600, EmeraldSoft, Emerald300, "Android"),
                        highlightBorder = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Web vs Android Proportion Bar
                Surface(
                    color = SlateMuted.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Distribusi Kanal Pengunjung",
                                style = MaterialTheme.typography.labelLarge,
                                color = Navy850
                            )
                            Text(
                                text = "Web $webPct% • Android $androidPct%",
                                style = MaterialTheme.typography.labelSmall,
                                color = Emerald700,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(SlateBorder)
                        ) {
                            if (webPct > 0) {
                                Box(
                                    modifier = Modifier
                                        .weight(webPct.toFloat().coerceAtLeast(1f))
                                        .height(10.dp)
                                        .background(JewelSky)
                                )
                            }
                            if (androidPct > 0) {
                                Box(
                                    modifier = Modifier
                                        .weight(androidPct.toFloat().coerceAtLeast(1f))
                                        .height(10.dp)
                                        .background(Emerald600)
                                )
                            }
                        }
                        if (analytics.lastUpdated.isNotBlank()) {
                            Text(
                                text = "Sinkronisasi analitik: ${analytics.lastUpdated}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                        }
                    }
                }

                // Daily Visitor Mini Trend if available from server
                if (analytics.dailyTrend.isNotEmpty()) {
                    val maxDaily = (analytics.dailyTrend.maxOfOrNull { it.total } ?: 1).coerceAtLeast(1)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Aktivitas Pengunjung Terkini",
                            style = MaterialTheme.typography.labelLarge,
                            color = Navy850
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            analytics.dailyTrend.takeLast(7).forEach { pt ->
                                val ratio = (pt.total.toFloat() / maxDaily.toFloat()).coerceIn(0.15f, 1f)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${pt.total}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Emerald700,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SlateMuted),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height((48 * ratio).dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(Emerald500, JewelSky)
                                                    )
                                                )
                                        )
                                    }
                                    Text(
                                        text = pt.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Most Visited Units via FlexBox FlowRow if provided
                if (analytics.topVisitedUnits.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Unit Paling Sering Dipantau Pengunjung",
                            style = MaterialTheme.typography.labelLarge,
                            color = Navy850
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            analytics.topVisitedUnits.take(6).forEach { unitStat ->
                                val unitSpec = SisekarJewelIcons.forUnitName(unitStat.unit)
                                Surface(
                                    color = unitSpec.containerBg.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(99.dp),
                                    border = BorderStroke(1.dp, unitSpec.tint.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .clickable { onSelectUnit(unitStat.unit) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = unitSpec.icon,
                                            contentDescription = null,
                                            tint = unitSpec.tint,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${unitStat.unit} (${unitStat.visits})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Navy850,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VisitorMetricBox(
    label: String,
    value: String,
    subtitle: String,
    spec: JewelIconSpec,
    modifier: Modifier = Modifier,
    highlightBorder: Boolean = false
) {
    Surface(
        color = if (highlightBorder) EmeraldSoft.copy(alpha = 0.25f) else SlateMuted.copy(alpha = 0.55f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (highlightBorder) 1.5.dp else 1.dp,
            color = if (highlightBorder) Emerald600.copy(alpha = 0.5f) else SlateBorder
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                ColorfulIconBadge(spec = spec, boxSize = 28.dp, iconSize = 15.dp, cornerRadius = 8.dp)
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = Navy850,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = spec.tint,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
