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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.PortalConnectionConfig
import com.example.data.model.PresentationTopic
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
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
import com.example.ui.theme.PorcelainBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted
import com.example.ui.viewmodel.DashboardSection
import com.example.ui.viewmodel.SisekarUiState
import com.example.ui.viewmodel.TrendMode
import com.example.ui.viewmodel.UnsurChartMode
import java.util.Locale

@Composable
fun SideNavigationDrawerContent(
    uiState: SisekarUiState,
    isOnWelcomeScreen: Boolean,
    onCloseDrawer: () -> Unit,
    onNavigateWelcome: () -> Unit,
    onNavigateDashboardSection: (DashboardSection) -> Unit,
    onSelectUnit: (String) -> Unit,
    onSwitchUnsurChartMode: (UnsurChartMode) -> Unit,
    onSwitchTrendMode: (TrendMode) -> Unit,
    onOpenPresentation: (PresentationTopic) -> Unit,
    onOpenSecurityCenter: () -> Unit,
    onPrintPdf: () -> Unit,
    onSharePdf: () -> Unit
) {
    val data = uiState.showcaseData
    var unitsExpanded by remember { mutableStateOf(false) }

    val visitorCountLabel = when {
        data.visitorAnalytics.totalVisits > 0 -> "${data.visitorAnalytics.totalVisits} Kunjungan"
        data.visitorAnalytics.localAndroidSessions > 0 -> "${data.visitorAnalytics.localAndroidSessions} Sesi Android"
        else -> "Web & Android"
    }

    ModalDrawerSheet(
        drawerContainerColor = PorcelainBg,
        modifier = Modifier.width(320.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Classic Executive Civic Navy Header inside Drawer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(colors = listOf(Navy900, Navy850, Navy800))
                    )
                    .statusBarsPadding()
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Color.White)
                                    .border(1.5.dp, Gold500, RoundedCornerShape(13.dp))
                                    .padding(4.dp)
                            ) {
                                AsyncImage(
                                    model = PortalConnectionConfig.RSUD_LOGO_URL,
                                    contentDescription = "Logo RSUD Aeramo",
                                    fallback = painterResource(id = R.drawable.ic_rsud_aeramo_badge),
                                    error = painterResource(id = R.drawable.ic_rsud_aeramo_badge),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Column {
                                Text(
                                    text = "RSUD AERAMO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Gold400,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Menu Eksekutif",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }
                        }
                        IconButton(
                            onClick = onCloseDrawer,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tutup menu", tint = Color.White)
                        }
                    }

                    // Live IKM Mini Summary Pill inside Drawer
                    Surface(
                        color = Color.White.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Gold500.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Skor IKM Terkini", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                                Text(
                                    text = "${String.format(Locale("id", "ID"), "%.2f", data.avgIkm)} • Mutu ${data.mutuGrade}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Gold400,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Surface(
                                color = Emerald500.copy(alpha = 0.24f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${data.totalResponden} Resp",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Emerald300,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Gold500)
            )

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "NAVIGASI UTAMA",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )

                DrawerNavItem(
                    label = "Laman Pembuka (Beranda)",
                    subtitle = "Sambutan Duta Digital RSUD",
                    spec = JewelIconSpec(Icons.Rounded.Home, JewelAmber, GoldSoft, Gold400, "Beranda"),
                    selected = isOnWelcomeScreen,
                    onClick = {
                        onCloseDrawer()
                        onNavigateWelcome()
                    },
                    modifier = Modifier.testTag("drawer_home_item")
                )

                DrawerNavItem(
                    label = "Ringkasan Eksekutif & KPI",
                    subtitle = "Skor IKM, Kepuasan & Keramahan",
                    spec = JewelIconSpec(Icons.Rounded.Dashboard, JewelIndigo, JewelIndigoSoft, JewelIndigoGlow, "KPI"),
                    selected = !isOnWelcomeScreen && uiState.activeDrawerSection == DashboardSection.KPI,
                    onClick = {
                        onCloseDrawer()
                        onNavigateDashboardSection(DashboardSection.KPI)
                    },
                    modifier = Modifier.testTag("drawer_kpi_item")
                )

                DrawerNavItem(
                    label = "Analitik Pengunjung Portal",
                    subtitle = "Pantau akses Web & Android ($visitorCountLabel)",
                    spec = JewelIconSpec(Icons.Rounded.Groups, Emerald600, EmeraldSoft, Emerald300, "Analitik Pengunjung"),
                    selected = !isOnWelcomeScreen && uiState.activeDrawerSection == DashboardSection.VISITOR_ANALYTICS,
                    onClick = {
                        onCloseDrawer()
                        onNavigateDashboardSection(DashboardSection.VISITOR_ANALYTICS)
                    },
                    modifier = Modifier.testTag("drawer_visitor_analytics_item")
                )

                DrawerNavItem(
                    label = "Fakta Menarik & Sorotan",
                    subtitle = "Temuan Unik untuk Diselidiki",
                    spec = JewelIconSpec(Icons.Rounded.Lightbulb, JewelAmber, GoldSoft, Gold400, "Sorotan"),
                    selected = !isOnWelcomeScreen && uiState.activeDrawerSection == DashboardSection.DISCOVERY,
                    onClick = {
                        onCloseDrawer()
                        onNavigateDashboardSection(DashboardSection.DISCOVERY)
                    }
                )

                DrawerNavItem(
                    label = "Cari & Eksplorasi Data",
                    subtitle = "Telusuri Indikator U1–U9 & Unit",
                    spec = JewelIconSpec(Icons.Rounded.Search, JewelSky, JewelSkySoft, JewelSkyGlow, "Eksplorasi"),
                    selected = !isOnWelcomeScreen && uiState.activeDrawerSection == DashboardSection.EXPLORE,
                    onClick = {
                        onCloseDrawer()
                        onNavigateDashboardSection(DashboardSection.EXPLORE)
                    }
                )

                DrawerNavItem(
                    label = "Keunggulan Suara Pasien",
                    subtitle = "3 Aspek Paling Diapresiasi",
                    spec = JewelIconSpec(Icons.Rounded.AutoAwesome, Emerald600, EmeraldSoft, Emerald300, "Keunggulan"),
                    selected = !isOnWelcomeScreen && uiState.activeDrawerSection == DashboardSection.TOP3,
                    onClick = {
                        onCloseDrawer()
                        onNavigateDashboardSection(DashboardSection.TOP3)
                    }
                )

                DrawerNavItem(
                    label = "Grafik 9 Unsur Pelayanan",
                    subtitle = "Mode: ${if (uiState.unsurChartMode == UnsurChartMode.BAR) "Batang" else "Radar"}",
                    spec = JewelIconSpec(Icons.Rounded.BarChart, JewelViolet, JewelVioletSoft, JewelVioletGlow, "9 Unsur"),
                    selected = !isOnWelcomeScreen && uiState.activeDrawerSection == DashboardSection.UNSUR_CHART,
                    onClick = {
                        onCloseDrawer()
                        onNavigateDashboardSection(DashboardSection.UNSUR_CHART)
                    },
                    modifier = Modifier.testTag("drawer_unsur_item")
                )

                // Quick inline switch for 9 Unsur Chart Mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 48.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuickPillToggle(
                        text = "Batang",
                        selected = uiState.unsurChartMode == UnsurChartMode.BAR,
                        activeColor = JewelViolet,
                        onClick = { onSwitchUnsurChartMode(UnsurChartMode.BAR) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickPillToggle(
                        text = "Radar",
                        selected = uiState.unsurChartMode == UnsurChartMode.RADAR,
                        activeColor = JewelViolet,
                        onClick = { onSwitchUnsurChartMode(UnsurChartMode.RADAR) },
                        modifier = Modifier.weight(1f)
                    )
                }

                DrawerNavItem(
                    label = "Tren Peningkatan Mutu",
                    subtitle = "Periode: ${if (uiState.trendMode == TrendMode.MONTHLY) "Bulanan" else "Mingguan"}",
                    spec = JewelIconSpec(Icons.Rounded.ShowChart, JewelTeal, JewelTealSoft, JewelTealGlow, "Tren"),
                    selected = !isOnWelcomeScreen && uiState.activeDrawerSection == DashboardSection.TREND_CHART,
                    onClick = {
                        onCloseDrawer()
                        onNavigateDashboardSection(DashboardSection.TREND_CHART)
                    }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 48.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuickPillToggle(
                        text = "Bulanan",
                        selected = uiState.trendMode == TrendMode.MONTHLY,
                        activeColor = JewelTeal,
                        onClick = { onSwitchTrendMode(TrendMode.MONTHLY) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickPillToggle(
                        text = "Mingguan",
                        selected = uiState.trendMode == TrendMode.WEEKLY,
                        activeColor = JewelTeal,
                        onClick = { onSwitchTrendMode(TrendMode.WEEKLY) },
                        modifier = Modifier.weight(1f)
                    )
                }

                DrawerNavItem(
                    label = "Peringkat Unit Layanan",
                    subtitle = "${data.unitHighlights.size} Unit Terukur",
                    spec = JewelIconSpec(Icons.Rounded.EmojiEvents, JewelOrange, JewelOrangeSoft, JewelOrangeGlow, "Peringkat"),
                    selected = !isOnWelcomeScreen && uiState.activeDrawerSection == DashboardSection.LEADERBOARD,
                    onClick = {
                        onCloseDrawer()
                        onNavigateDashboardSection(DashboardSection.LEADERBOARD)
                    }
                )

                HorizontalDivider(color = SlateBorder, modifier = Modifier.padding(vertical = 4.dp))

                // Expandable Classic Vertical Unit Filter Accordion inside Drawer
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { unitsExpanded = !unitsExpanded }
                        .testTag("drawer_unit_accordion")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                ColorfulIconBadge(
                                    spec = JewelIconSpec(Icons.Rounded.Business, JewelSky, JewelSkySoft, JewelSkyGlow, "Filter Unit"),
                                    boxSize = 36.dp,
                                    iconSize = 18.dp
                                )
                                Column {
                                    Text("Filter Unit Layanan", style = MaterialTheme.typography.labelLarge, color = Navy850)
                                    Text(
                                        text = if (uiState.selectedUnit == "ALL") "Semua Unit Layanan" else uiState.selectedUnit,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = JewelSky,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (unitsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = InkSecondary
                            )
                        }

                        AnimatedVisibility(
                            visible = unitsExpanded,
                            enter = expandVertically(),
                            exit = shrinkVertically()
                        ) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                UnitFilterDrawerRow(
                                    name = "Semua Unit Layanan",
                                    scoreText = String.format(Locale("id", "ID"), "%.2f", data.avgIkm),
                                    isSelected = uiState.selectedUnit == "ALL",
                                    onClick = {
                                        onSelectUnit("ALL")
                                        onCloseDrawer()
                                        onNavigateDashboardSection(DashboardSection.TOP)
                                    }
                                )
                                data.unitHighlights.forEach { unit ->
                                    UnitFilterDrawerRow(
                                        name = unit.unit,
                                        scoreText = String.format(Locale("id", "ID"), "%.2f", unit.avgIkm),
                                        isSelected = uiState.selectedUnit == unit.unit,
                                        onClick = {
                                            onSelectUnit(unit.unit)
                                            onCloseDrawer()
                                            onNavigateDashboardSection(DashboardSection.TOP)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = SlateBorder, modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = "AKSI EKSEKUTIF",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )

                DrawerNavItem(
                    label = "Putar Presentasi Pimpinan",
                    subtitle = "Analisis Interaktif + Suara Narator",
                    spec = JewelIconSpec(Icons.Rounded.Insights, JewelRose, JewelRoseSoft, JewelRoseGlow, "Presentasi"),
                    selected = false,
                    onClick = {
                        onCloseDrawer()
                        onOpenPresentation(PresentationTopic.EXECUTIVE)
                    },
                    modifier = Modifier.testTag("drawer_presentation_item")
                )

                DrawerNavItem(
                    label = "Promosi RSUD Nagekeo",
                    subtitle = "Etalase Kebanggaan Masyarakat",
                    spec = JewelIconSpec(Icons.Rounded.Campaign, Emerald600, EmeraldSoft, Emerald300, "Promosi"),
                    selected = false,
                    onClick = {
                        onCloseDrawer()
                        onOpenPresentation(PresentationTopic.PROMO)
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = GoldSoft,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Gold500.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onCloseDrawer()
                                onPrintPdf()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 11.dp, horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Print, contentDescription = null, tint = JewelAmber, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cetak PDF", style = MaterialTheme.typography.labelMedium, color = Navy900)
                        }
                    }

                    Surface(
                        color = EmeraldSoft,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onCloseDrawer()
                                onSharePdf()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 11.dp, horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = Emerald600, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bagikan", style = MaterialTheme.typography.labelMedium, color = Emerald600)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Interactive Security & Zero-PII verification pill inside Drawer
                Surface(
                    color = SlateMuted,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onCloseDrawer()
                            onOpenSecurityCenter()
                        }
                        .testTag("drawer_security_item")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = "Keamanan Siber", tint = Emerald600, modifier = Modifier.size(16.dp))
                        Text(
                            text = "${uiState.securityPosture.shieldLevelLabel} • Zero PII",
                            style = MaterialTheme.typography.labelSmall,
                            color = Navy850,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Detail",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald600,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerNavItem(
    label: String,
    subtitle: String,
    spec: JewelIconSpec,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) spec.containerBg.copy(alpha = 0.55f) else Color.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) spec.tint.copy(alpha = 0.6f) else SlateBorder
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ColorfulIconBadge(spec = spec, boxSize = 38.dp, iconSize = 19.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = Navy850,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.PlayCircle,
                    contentDescription = null,
                    tint = spec.tint,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickPillToggle(
    text: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) activeColor else Color.White,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) activeColor else SlateBorder),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White else InkSecondary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun UnitFilterDrawerRow(
    name: String,
    scoreText: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) EmeraldSoft else SlateMuted)
            .border(1.dp, if (isSelected) Emerald600 else Color.Transparent, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = Navy850,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "IKM $scoreText",
            style = MaterialTheme.typography.labelSmall,
            color = Emerald600,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
