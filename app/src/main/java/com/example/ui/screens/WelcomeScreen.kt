package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.PortalConnectionConfig
import com.example.data.remote.SisekarNetworkClient
import com.example.ui.components.ColorfulIconBadge
import com.example.ui.components.SisekarJewelIcons
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.JewelPinkGlow
import com.example.ui.theme.JewelSkyGlow
import com.example.ui.theme.JewelVioletGlow
import com.example.ui.theme.Navy850
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950
import com.example.ui.viewmodel.DashboardSection
import com.example.ui.viewmodel.SisekarUiState
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun WelcomeScreen(
    uiState: SisekarUiState,
    onOpenDrawer: () -> Unit,
    onEnterDashboard: () -> Unit,
    onOpenPresentation: () -> Unit,
    onQuickJumpSection: (DashboardSection) -> Unit = { onEnterDashboard() },
    onOpenSecurityCenter: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Navy950, Navy850, IndigoDeep),
                    start = Offset.Zero,
                    end = Offset(1200f, 1800f)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(JewelVioletGlow.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.42f),
                        radius = size.maxDimension * 0.46f
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.42f),
                    radius = size.maxDimension * 0.46f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Emerald500.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.16f, size.height * 0.82f),
                        radius = size.maxDimension * 0.44f
                    ),
                    center = Offset(size.width * 0.16f, size.height * 0.82f),
                    radius = size.maxDimension * 0.44f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Gold500.copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.10f),
                        radius = size.maxDimension * 0.35f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.10f),
                    radius = size.maxDimension * 0.35f
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            WelcomeHeader(
                shieldLabel = uiState.securityPosture.shieldLevelLabel,
                onOpenDrawer = onOpenDrawer,
                onOpenSecurityCenter = onOpenSecurityCenter
            )

            Spacer(modifier = Modifier.height(14.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 720.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(28.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1.1f)) {
                            WelcomeTextAndCta(
                                uiState = uiState,
                                onEnterDashboard = onEnterDashboard,
                                onOpenPresentation = onOpenPresentation,
                                onQuickJumpSection = onQuickJumpSection
                            )
                        }
                        Box(
                            modifier = Modifier.weight(0.9f),
                            contentAlignment = Alignment.Center
                        ) {
                            WelcomeOrbitStage(
                                uiState = uiState,
                                customWelcomeImageUrl = uiState.config.welcomeImageUrl,
                                onQuickJumpSection = onQuickJumpSection,
                                onOpenPresentation = onOpenPresentation
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        WelcomeOrbitStage(
                            uiState = uiState,
                            customWelcomeImageUrl = uiState.config.welcomeImageUrl,
                            onQuickJumpSection = onQuickJumpSection,
                            onOpenPresentation = onOpenPresentation
                        )
                        WelcomeTextAndCta(
                            uiState = uiState,
                            onEnterDashboard = onEnterDashboard,
                            onOpenPresentation = onOpenPresentation,
                            onQuickJumpSection = onQuickJumpSection
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            WelcomeFooter(
                shieldLabel = uiState.securityPosture.shieldLevelLabel,
                onOpenSecurityCenter = onOpenSecurityCenter
            )
        }
    }
}

@Composable
private fun WelcomeHeader(
    shieldLabel: String,
    onOpenDrawer: () -> Unit,
    onOpenSecurityCenter: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(1.dp, Gold500.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .testTag("welcome_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "Buka panel menu samping",
                    tint = Gold400
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color.White)
                    .border(2.dp, Gold500.copy(alpha = 0.85f), RoundedCornerShape(13.dp))
                    .padding(4.dp),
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

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PEMERINTAH KABUPATEN NAGEKEO",
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold500,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "RSUD Aeramo • SISEKAR",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            color = Emerald500.copy(alpha = 0.20f),
            shape = RoundedCornerShape(99.dp),
            border = BorderStroke(1.dp, Emerald300.copy(alpha = 0.55f)),
            modifier = Modifier
                .clip(RoundedCornerShape(99.dp))
                .clickable(onClick = onOpenSecurityCenter)
                .testTag("welcome_security_badge")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = shieldLabel,
                    tint = Emerald300,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Aman",
                    style = MaterialTheme.typography.labelSmall,
                    color = Emerald300,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun WelcomeOrbitStage(
    uiState: SisekarUiState,
    customWelcomeImageUrl: String,
    onQuickJumpSection: (DashboardSection) -> Unit,
    onOpenPresentation: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "welcome_orbit")
    val orbitProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val sparkPulse by infiniteTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "spark_pulse"
    )

    val icons = SisekarJewelIcons.orbitIcons
    var selectedOrbitIdx by remember { mutableIntStateOf(2) }
    val activeSpec = icons.getOrElse(selectedOrbitIdx) { icons.first() }
    val data = uiState.showcaseData
    val resolvedUrl = SisekarNetworkClient.normalizeDriveImageUrl(customWelcomeImageUrl)

    val dynamicHint = remember(selectedOrbitIdx, data) {
        when (selectedOrbitIdx) {
            0 -> {
                val u6 = data.unsurScores.find { it.code == "U6" || it.code == "U5" }
                if (u6 != null) "${u6.publicLabel}: skor ${String.format(Locale("id", "ID"), "%.1f", u6.ikmScore)} IKM." else activeSpec.discoveryHint
            }
            1 -> if (data.totalResponden > 0) "${data.keramahanRate.toInt()}% pasien memuji keramahan dan empati petugas." else activeSpec.discoveryHint
            2 -> data.topUnit?.let { "${it.unit} memimpin dengan IKM ${String.format(Locale("id", "ID"), "%.2f", it.avgIkm)}!" } ?: activeSpec.discoveryHint
            3 -> {
                val u8 = data.unsurScores.find { it.code == "U8" }
                if (u8 != null) "Penilaian fasilitas ruang: ${String.format(Locale("id", "ID"), "%.1f", u8.ikmScore)} IKM." else activeSpec.discoveryHint
            }
            4 -> if (data.unsurScores.isNotEmpty()) "${data.unsurScores.size} unsur layanan siap dibedah lewat grafik & radar." else activeSpec.discoveryHint
            5 -> if (data.trendMonthly.isNotEmpty()) "Periode terbaru (${data.trendMonthly.last().label}): IKM ${String.format(Locale("id", "ID"), "%.1f", data.trendMonthly.last().avgIkm)}." else activeSpec.discoveryHint
            else -> activeSpec.discoveryHint
        }
    }

    val targetSection = when (selectedOrbitIdx) {
        0, 3, 4 -> DashboardSection.UNSUR_CHART
        1 -> DashboardSection.KPI
        2 -> DashboardSection.LEADERBOARD
        5 -> DashboardSection.TREND_CHART
        else -> DashboardSection.EXPLORE
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth(0.86f)
                .aspectRatio(0.66f),
            contentAlignment = Alignment.Center
        ) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }
            val cx = widthPx * 0.5f
            val cy = heightPx * 0.54f
            val rx = widthPx * 0.42f
            val ry = heightPx * 0.14f

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            activeSpec.borderGlow.copy(alpha = 0.42f),
                            JewelSkyGlow.copy(alpha = 0.20f),
                            Gold500.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.minDimension * 0.56f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = size.minDimension * 0.56f
                )

                val sparks = listOf(
                    Triple(0.14f, 0.12f, JewelSkyGlow),
                    Triple(0.86f, 0.18f, Gold400),
                    Triple(0.12f, 0.80f, Emerald300),
                    Triple(0.88f, 0.74f, JewelPinkGlow),
                    Triple(0.50f, 0.06f, JewelVioletGlow)
                )
                sparks.forEachIndexed { idx, (fx, fy, color) ->
                    val pulse = if (idx % 2 == 0) sparkPulse else (2.05f - sparkPulse)
                    drawCircle(
                        color = color.copy(alpha = 0.85f),
                        radius = 4.dp.toPx() * pulse,
                        center = Offset(size.width * fx, size.height * fy)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 1.8.dp.toPx() * pulse,
                        center = Offset(size.width * fx, size.height * fy)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .aspectRatio(9f / 16f)
                    .zIndex(2f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF1D1847))
                    .border(1.5.dp, activeSpec.borderGlow.copy(alpha = 0.45f), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (resolvedUrl.isNotEmpty()) {
                    AsyncImage(
                        model = resolvedUrl,
                        contentDescription = "Duta Digital Pelayanan RSUD Aeramo",
                        fallback = painterResource(id = R.drawable.img_welcome_presenter),
                        error = painterResource(id = R.drawable.img_welcome_presenter),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_welcome_presenter),
                        contentDescription = "Duta Digital Pelayanan RSUD Aeramo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    Navy950.copy(alpha = 0.45f)
                                )
                            )
                        )
                )
            }

            val badgeSizePx = with(density) { 42.dp.toPx() }
            icons.forEachIndexed { index, spec ->
                val angle = (orbitProgress * 2.0 * PI) + (index * 2.0 * PI / icons.size)
                val sinA = sin(angle).toFloat()
                val cosA = cos(angle).toFloat()
                val bob = sin((orbitProgress * 4.0 * PI) + index * 1.4).toFloat() * with(density) { 5.dp.toPx() }
                val x = cx + rx * cosA - badgeSizePx / 2f
                val y = cy + ry * sinA + bob - badgeSizePx / 2f
                val depth = (sinA + 1f) / 2f
                val isSelected = index == selectedOrbitIdx
                val scaleVal = (0.78f + 0.30f * depth) * (if (isSelected) 1.15f else 1f)
                val alphaVal = if (isSelected) 1f else (0.55f + 0.45f * depth)

                ColorfulIconBadge(
                    spec = spec,
                    boxSize = 42.dp,
                    iconSize = 21.dp,
                    cornerRadius = 14.dp,
                    darkGlassStyle = true,
                    pulseGlow = isSelected,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                        .scale(scaleVal)
                        .alpha(alphaVal)
                        .zIndex(if (isSelected) 5f else if (sinA > 0f) 4f else 1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedOrbitIdx = index }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.TouchApp,
                contentDescription = null,
                tint = Gold400,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "KETUK IKON MELAYANG UNTUK MENGINTIP DATA",
                style = MaterialTheme.typography.labelSmall,
                color = Gold500.copy(alpha = 0.95f),
                textAlign = TextAlign.Center,
                letterSpacing = 0.8.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Orbit Discovery Card
        AnimatedContent(
            targetState = selectedOrbitIdx,
            label = "orbit_discovery_card"
        ) { idx ->
            val currentSpec = icons.getOrElse(idx) { icons.first() }
            Surface(
                color = Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, currentSpec.borderGlow.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        if (idx == 7) onOpenPresentation() else onQuickJumpSection(targetSection)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ColorfulIconBadge(
                        spec = currentSpec,
                        boxSize = 42.dp,
                        iconSize = 21.dp,
                        darkGlassStyle = true,
                        pulseGlow = true
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = currentSpec.discoveryTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = dynamicHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE2E8F0),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = currentSpec.borderGlow.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Buka bagian ini",
                            tint = currentSpec.borderGlow,
                            modifier = Modifier.padding(8.dp).size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeTextAndCta(
    uiState: SisekarUiState,
    onEnterDashboard: () -> Unit,
    onOpenPresentation: () -> Unit,
    onQuickJumpSection: (DashboardSection) -> Unit
) {
    val data = uiState.showcaseData
    val ikmText = if (data.totalResponden > 0) {
        String.format(Locale("id", "ID"), "%.2f", data.avgIkm)
    } else "--"
    val respondenText = NumberFormat.getIntegerInstance(Locale("id", "ID")).format(data.totalResponden)

    var previewTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            color = Emerald500.copy(alpha = 0.18f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Emerald300.copy(alpha = 0.38f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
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
                    text = "Portal Transparansi Publik & Pemantauan Pimpinan Daerah",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFA7F3D0)
                )
            }
        }

        Text(
            text = buildAnnotatedString {
                append("Wajah Baru Pelayanan Kesehatan ")
                withStyle(SpanStyle(color = Gold500)) {
                    append("Kabupaten Nagekeo")
                }
            },
            style = MaterialTheme.typography.displayLarge,
            color = Color.White
        )

        Text(
            text = "Selamat datang di Portal Publik & Executive Dashboard RSUD Aeramo. Jelajahi langsung Indeks Kepuasan Masyarakat (IKM), grafik radar 9 unsur pelayanan, serta unit unggulan secara interaktif.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFFE2E8F0)
        )

        // Interactive Quick Curiosity Tabs on Welcome Screen
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Skor IKM", "Unit Juara", "Aspek Unggul").forEachIndexed { idx, label ->
                val selected = previewTab == idx
                Surface(
                    color = if (selected) Gold500 else Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(99.dp),
                    border = BorderStroke(1.dp, if (selected) Gold400 else Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .clickable { previewTab = idx }
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) Navy900 else Color(0xFFE2E8F0),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Surface(
            color = Color.White.copy(alpha = 0.09f),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Gold500.copy(alpha = 0.38f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable {
                    when (previewTab) {
                        1 -> onQuickJumpSection(DashboardSection.LEADERBOARD)
                        2 -> onQuickJumpSection(DashboardSection.TOP3)
                        else -> onEnterDashboard()
                    }
                }
        ) {
            AnimatedContent(targetState = previewTab, label = "welcome_stat_switch") { tab ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (tab) {
                        1 -> {
                            val topU = data.topUnit
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                ColorfulIconBadge(
                                    spec = SisekarJewelIcons.kpiTopUnit,
                                    boxSize = 48.dp,
                                    iconSize = 24.dp,
                                    darkGlassStyle = true
                                )
                                Column {
                                    Text(
                                        text = "UNIT LAYANAN TERFAVORIT SAAT INI",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Gold400
                                    )
                                    Text(
                                        text = topU?.unit ?: "Memuat peringkat unit...",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = topU?.let {
                                            "IKM ${String.format(Locale("id", "ID"), "%.2f", it.avgIkm)} • ${it.responden} responden"
                                        } ?: "Ketuk untuk melihat semua unit",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Emerald300
                                    )
                                }
                            }
                        }
                        2 -> {
                            val topItem = data.top3Highlights.firstOrNull()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                ColorfulIconBadge(
                                    spec = topItem?.let { SisekarJewelIcons.forUnsurCode(it.code) }
                                        ?: SisekarJewelIcons.sectionDiscovery,
                                    boxSize = 48.dp,
                                    iconSize = 24.dp,
                                    darkGlassStyle = true
                                )
                                Column {
                                    Text(
                                        text = "ASPEK PALING DIAPRESIASI PASIEN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Gold400
                                    )
                                    Text(
                                        text = topItem?.publicLabel ?: "Memuat 9 unsur...",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = topItem?.let {
                                            "${it.code} • ${it.satisfiedPct.toInt()}% puas (Skor ${String.format(Locale("id", "ID"), "%.2f", it.avgScore)})"
                                        } ?: "Ketuk untuk membedah 9 unsur",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Emerald300
                                    )
                                }
                            }
                        }
                        else -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Emerald500.copy(alpha = 0.22f))
                                        .border(1.dp, Emerald300.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = "Skor IKM",
                                        tint = Gold400,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "SKOR IKM RSUD AERAMO TERKINI",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFCBD5E1)
                                    )
                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = ikmText,
                                            style = MaterialTheme.typography.displayMedium,
                                            color = Color.White
                                        )
                                        Text(
                                            text = if (data.totalResponden > 0) {
                                                "Mutu ${data.mutuGrade} (${data.mutuLabel})"
                                            } else if (uiState.isLoading) {
                                                "Menghubungkan ke server..."
                                            } else {
                                                "Mutu ${data.mutuGrade} (${data.mutuLabel})"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Emerald300,
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Responden",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFCBD5E1)
                                )
                                Text(
                                    text = respondenText,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Gold400,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onEnterDashboard,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold500,
                    contentColor = Navy900
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("enter_dashboard_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Eksplorasi Executive Dashboard",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            OutlinedButton(
                onClick = onOpenPresentation,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFA7F3D0)),
                border = BorderStroke(1.dp, Emerald300.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayCircle,
                    contentDescription = null,
                    tint = Emerald300,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Putar Paparan & Promosi RSUD Aeramo", style = MaterialTheme.typography.labelLarge)
            }
        }

        // Menu FlexBox Langsung di Antarmuka HP (Laman Pembuka)
        WelcomeFlexBoxMenuBar(
            totalVisits = data.visitorAnalytics.totalVisits.takeIf { it > 0 } ?: data.visitorAnalytics.localAndroidSessions,
            onQuickJumpSection = onQuickJumpSection
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeFlexBoxMenuBar(
    totalVisits: Int,
    onQuickJumpSection: (DashboardSection) -> Unit
) {
    val visitText = if (totalVisits > 0) "$totalVisits akses" else "Web & Android"
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, Gold500.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "MENU CEPAT FLEXBOX PORTAL",
            style = MaterialTheme.typography.labelSmall,
            color = Gold400,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 3
        ) {
            WelcomeFlexChip(
                label = "Ringkasan KPI",
                icon = Icons.Rounded.Dashboard,
                accent = Gold400,
                onClick = { onQuickJumpSection(DashboardSection.KPI) },
                modifier = Modifier.weight(1f)
            )
            WelcomeFlexChip(
                label = "Pengunjung ($visitText)",
                icon = Icons.Rounded.Groups,
                accent = Emerald300,
                onClick = { onQuickJumpSection(DashboardSection.VISITOR_ANALYTICS) },
                modifier = Modifier.weight(1.3f)
            )
            WelcomeFlexChip(
                label = "Grafik 9 Unsur",
                icon = Icons.Rounded.BarChart,
                accent = JewelSkyGlow,
                onClick = { onQuickJumpSection(DashboardSection.UNSUR_CHART) },
                modifier = Modifier.weight(1f)
            )
            WelcomeFlexChip(
                label = "Peringkat Unit",
                icon = Icons.Rounded.EmojiEvents,
                accent = Gold400,
                onClick = { onQuickJumpSection(DashboardSection.LEADERBOARD) },
                modifier = Modifier.weight(1f)
            )
            WelcomeFlexChip(
                label = "Cari Data",
                icon = Icons.Rounded.Search,
                accent = JewelPinkGlow,
                onClick = { onQuickJumpSection(DashboardSection.EXPLORE) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun WelcomeFlexChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.10f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WelcomeFooter(
    shieldLabel: String,
    onOpenSecurityCenter: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenSecurityCenter)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = "Zero PII",
                tint = Emerald300,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "$shieldLabel • Zero PII (Ketuk Detail Keamanan)",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFE2E8F0)
            )
        }
        Text(
            text = "Standar PermenPAN-RB No. 14 Tahun 2017 • copyrightby/@6⭐🇮🇩#G-drive*G-spreadsheet@G-AppsScript#Tech#",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8),
            textAlign = TextAlign.Center
        )
    }
}
