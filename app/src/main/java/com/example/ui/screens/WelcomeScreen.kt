package com.example.ui.screens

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayCircle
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
    onOpenPresentation: () -> Unit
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
            WelcomeHeader(onOpenDrawer = onOpenDrawer)

            Spacer(modifier = Modifier.height(16.dp))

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
                                onOpenPresentation = onOpenPresentation
                            )
                        }
                        Box(
                            modifier = Modifier.weight(0.9f),
                            contentAlignment = Alignment.Center
                        ) {
                            WelcomeOrbitStage(customWelcomeImageUrl = uiState.config.welcomeImageUrl)
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        WelcomeOrbitStage(customWelcomeImageUrl = uiState.config.welcomeImageUrl)
                        WelcomeTextAndCta(
                            uiState = uiState,
                            onEnterDashboard = onEnterDashboard,
                            onOpenPresentation = onOpenPresentation
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            WelcomeFooter()
        }
    }
}

@Composable
private fun WelcomeHeader(
    onOpenDrawer: () -> Unit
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

            Column {
                Text(
                    text = "PEMERINTAH KABUPATEN NAGEKEO",
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold500,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "RSUD Aeramo • SISEKAR",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun WelcomeOrbitStage(
    customWelcomeImageUrl: String
) {
    val infiniteTransition = rememberInfiniteTransition(label = "welcome_orbit")
    val orbitProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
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
    val resolvedUrl = SisekarNetworkClient.normalizeDriveImageUrl(customWelcomeImageUrl)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Fit full 9:16 presenter portrait comfortably within screen bounds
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
            val rx = widthPx * 0.41f
            val ry = heightPx * 0.14f

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            JewelVioletGlow.copy(alpha = 0.44f),
                            JewelSkyGlow.copy(alpha = 0.22f),
                            Gold500.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.minDimension * 0.55f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = size.minDimension * 0.55f
                )

                val sparks = listOf(
                    Triple(0.14f, 0.12f, JewelSkyGlow),
                    Triple(0.86f, 0.18f, Gold400),
                    Triple(0.12f, 0.80f, Emerald300),
                    Triple(0.88f, 0.74f, JewelPinkGlow)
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

            // Full-fit portrait frame with matched soft purple/navy glow border
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .aspectRatio(9f / 16f)
                    .zIndex(2f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF1D1847))
                    .border(1.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(28.dp)),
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

            val badgeSizePx = with(density) { 40.dp.toPx() }
            icons.forEachIndexed { index, spec ->
                val angle = (orbitProgress * 2.0 * PI) + (index * 2.0 * PI / icons.size)
                val sinA = sin(angle).toFloat()
                val cosA = cos(angle).toFloat()
                val bob = sin((orbitProgress * 4.0 * PI) + index * 1.4).toFloat() * with(density) { 5.dp.toPx() }
                val x = cx + rx * cosA - badgeSizePx / 2f
                val y = cy + ry * sinA + bob - badgeSizePx / 2f
                val depth = (sinA + 1f) / 2f
                val scaleVal = 0.78f + 0.30f * depth
                val alphaVal = 0.50f + 0.50f * depth

                ColorfulIconBadge(
                    spec = spec,
                    boxSize = 40.dp,
                    iconSize = 20.dp,
                    cornerRadius = 13.dp,
                    darkGlassStyle = true,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                        .scale(scaleVal)
                        .alpha(alphaVal)
                        .zIndex(if (sinA > 0f) 4f else 1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "TRANSFORMASI DIGITAL NAGEKEO • BUDAYA & PELAYANAN MODERN",
            style = MaterialTheme.typography.labelSmall,
            color = Gold500.copy(alpha = 0.92f),
            textAlign = TextAlign.Center,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun WelcomeTextAndCta(
    uiState: SisekarUiState,
    onEnterDashboard: () -> Unit,
    onOpenPresentation: () -> Unit
) {
    val data = uiState.showcaseData
    val ikmText = if (data.totalResponden > 0) {
        String.format(Locale("id", "ID"), "%.2f", data.avgIkm)
    } else "--"
    val respondenText = NumberFormat.getIntegerInstance(Locale("id", "ID")).format(data.totalResponden)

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
            text = "Selamat datang di Portal Publik & Executive Dashboard RSUD Aeramo. Pantau langsung Indeks Kepuasan Masyarakat (IKM), capaian 9 unsur pelayanan publik, serta peringkat unit layanan unggulan secara transparan dan terukur.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFFE2E8F0)
        )

        Surface(
            color = Color.White.copy(alpha = 0.09f),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Gold500.copy(alpha = 0.38f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                Text(
                    text = "Buka Executive Dashboard",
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
    }
}

@Composable
private fun WelcomeFooter() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(16.dp))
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
                text = "Data Agregat Resmi • Zero PII (Tanpa Identitas Pasien)",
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
