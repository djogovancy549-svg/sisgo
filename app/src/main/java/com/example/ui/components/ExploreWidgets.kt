package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PresentationTopic
import com.example.data.model.PublicShowcaseData
import com.example.data.model.UnsurScore
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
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
import com.example.ui.theme.JewelTeal
import com.example.ui.theme.JewelTealGlow
import com.example.ui.theme.JewelTealSoft
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy850
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted
import java.util.Locale

private enum class ExplorerQuickTab(val label: String) {
    NONE("Jelajah"),
    TOP("Skor Tertinggi"),
    FOCUS("Perlu Fokus"),
    UNITS("Semua Unit")
}

private data class SpotlightFact(
    val badge: String,
    val title: String,
    val metric: String,
    val detail: String,
    val iconSpec: JewelIconSpec,
    val accent: Color,
    val onClick: () -> Unit
)

@Composable
fun UnitQuickFilterStrip(
    selectedUnit: String,
    availableUnits: List<String>,
    unitScores: Map<String, Double>,
    onSelectUnit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val allUnits = remember(availableUnits) {
        listOf("ALL") + availableUnits.distinct()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ColorfulIconBadge(
                    spec = SisekarJewelIcons.sectionExplore,
                    boxSize = 30.dp,
                    iconSize = 16.dp,
                    cornerRadius = 9.dp
                )
                Text(
                    text = "Pilih Unit Layanan Cepat",
                    style = MaterialTheme.typography.titleMedium,
                    color = Navy850,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = "${availableUnits.size} unit",
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(allUnits, key = { it }) { unitKey ->
                val isSelected = selectedUnit == unitKey
                val label = if (unitKey == "ALL") "Semua Unit" else unitKey
                val spec = SisekarJewelIcons.forUnitName(unitKey)
                val score = unitScores[unitKey]

                Surface(
                    color = if (isSelected) Navy850 else Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) Gold500 else SlateBorder
                    ),
                    shadowElevation = if (isSelected) 4.dp else 1.dp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectUnit(unitKey) }
                        .testTag("unit_chip_${unitKey.lowercase().replace(" ", "_")}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ColorfulIconBadge(
                            spec = spec,
                            boxSize = 30.dp,
                            iconSize = 16.dp,
                            cornerRadius = 9.dp,
                            darkGlassStyle = isSelected
                        )
                        Column {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.White else Navy850,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (score != null && score > 0.0) {
                                Text(
                                    text = "IKM ${String.format(Locale("id", "ID"), "%.1f", score)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) Gold400 else Emerald700,
                                    fontWeight = FontWeight.Bold
                                )
                            } else if (unitKey == "ALL") {
                                Text(
                                    text = "Gabungan RSUD",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) Emerald300 else InkMuted
                                )
                            }
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Aktif",
                                tint = Emerald300,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CuriositySpotlightCarousel(
    data: PublicShowcaseData,
    onOpenUnsurDetail: (UnsurScore) -> Unit,
    onOpenKpiDetail: (String) -> Unit,
    onOpenTrendDetail: (Int) -> Unit,
    onOpenPresentation: (PresentationTopic) -> Unit,
    modifier: Modifier = Modifier
) {
    val facts = remember(data) {
        buildList {
            val bestUnsur = data.unsurScores.maxByOrNull { it.ikmScore }
            val focusUnsur = data.unsurScores.minByOrNull { it.ikmScore }
            val topUnit = data.topUnit

            if (bestUnsur != null) {
                add(
                    SpotlightFact(
                        badge = "TEMUAN #1",
                        title = "Aspek Paling Dipuji",
                        metric = "${bestUnsur.code} • ${String.format(Locale("id", "ID"), "%.1f", bestUnsur.ikmScore)}",
                        detail = "${bestUnsur.publicLabel} meraih ${bestUnsur.satisfiedPct.toInt()}% apresiasi pasien.",
                        iconSpec = SisekarJewelIcons.forUnsurCode(bestUnsur.code),
                        accent = Emerald600,
                        onClick = { onOpenUnsurDetail(bestUnsur) }
                    )
                )
            }

            if (focusUnsur != null) {
                add(
                    SpotlightFact(
                        badge = "PELUANG",
                        title = "Prioritas Peningkatan",
                        metric = "${focusUnsur.code} • ${String.format(Locale("id", "ID"), "%.1f", focusUnsur.ikmScore)}",
                        detail = "${focusUnsur.publicLabel} paling potensial ditingkatkan.",
                        iconSpec = JewelIconSpec(Icons.Rounded.Flag, JewelOrange, JewelOrangeSoft, JewelOrangeGlow, "Prioritas"),
                        accent = JewelOrange,
                        onClick = { onOpenUnsurDetail(focusUnsur) }
                    )
                )
            }

            if (topUnit != null) {
                val matchingHighlight = data.unitHighlights.find { it.unit == topUnit.unit }
                val detailText = if (matchingHighlight != null) {
                    "Didukung ${topUnit.responden} responden (${matchingHighlight.kepuasanRate.toInt()}% puas)."
                } else {
                    "Didukung ${topUnit.responden} responden terverifikasi."
                }
                add(
                    SpotlightFact(
                        badge = "UNIT JUARA",
                        title = topUnit.unit,
                        metric = "IKM ${String.format(Locale("id", "ID"), "%.2f", topUnit.avgIkm)}",
                        detail = detailText,
                        iconSpec = JewelIconSpec(Icons.Rounded.EmojiEvents, JewelAmber, GoldSoft, Gold400, "Unit Juara"),
                        accent = JewelAmber,
                        onClick = { onOpenKpiDetail("topUnit") }
                    )
                )
            }

            if (data.trendMonthly.size >= 2) {
                val last = data.trendMonthly.last()
                val prev = data.trendMonthly[data.trendMonthly.lastIndex - 1]
                val diff = last.avgIkm - prev.avgIkm
                val sign = if (diff >= 0) "+" else ""
                add(
                    SpotlightFact(
                        badge = "DINAMIKA",
                        title = "Tren ${last.label}",
                        metric = "$sign${String.format(Locale("id", "ID"), "%.2f", diff)} poin",
                        detail = "Dibanding ${prev.label} (${String.format(Locale("id", "ID"), "%.1f", prev.avgIkm)} → ${String.format(Locale("id", "ID"), "%.1f", last.avgIkm)}).",
                        iconSpec = JewelIconSpec(Icons.Rounded.TrendingUp, JewelTeal, JewelTealSoft, JewelTealGlow, "Tren"),
                        accent = JewelTeal,
                        onClick = { onOpenTrendDetail(data.trendMonthly.lastIndex) }
                    )
                )
            }

            add(
                SpotlightFact(
                    badge = "TANYA DATA",
                    title = "Penasaran Detail Lain?",
                    metric = "Analisis Interaktif",
                    detail = "Ajukan pertanyaan apa saja atau putar paparan suara pimpinan.",
                    iconSpec = JewelIconSpec(Icons.Rounded.Psychology, JewelPink, JewelPinkSoft, JewelPinkGlow, "Tanya Data"),
                    accent = JewelPink,
                    onClick = { onOpenPresentation(PresentationTopic.CUSTOM) }
                )
            )
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                ColorfulIconBadge(
                    spec = SisekarJewelIcons.sectionDiscovery,
                    boxSize = 34.dp,
                    iconSize = 18.dp,
                    cornerRadius = 10.dp,
                    pulseGlow = true
                )
                Column {
                    Text(
                        text = "Fakta Menarik untuk Diselidiki",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Navy850
                    )
                    Text(
                        text = "Geser & ketuk kartu temuan untuk membuka rinciannya",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(facts) { fact ->
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, fact.accent.copy(alpha = 0.25f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .width(236.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = fact.onClick)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Decorative subtle watermark icon in top-right corner
                        Icon(
                            imageVector = fact.iconSpec.icon,
                            contentDescription = null,
                            tint = fact.accent.copy(alpha = 0.08f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 12.dp, y = (-8).dp)
                                .size(76.dp)
                        )

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(fact.accent, fact.iconSpec.borderGlow)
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
                                    Surface(
                                        color = fact.iconSpec.containerBg,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = fact.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = fact.accent,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    ColorfulIconBadge(
                                        spec = fact.iconSpec,
                                        boxSize = 36.dp,
                                        iconSize = 18.dp,
                                        cornerRadius = 11.dp
                                    )
                                }

                                Text(
                                    text = fact.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = fact.metric,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Navy850,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = fact.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Selidiki data",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = fact.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = fact.accent,
                                        modifier = Modifier.size(14.dp)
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

@Composable
fun DataExplorerSearchCard(
    data: PublicShowcaseData,
    selectedUnit: String,
    onOpenUnsurDetail: (UnsurScore) -> Unit,
    onSelectUnit: (String) -> Unit,
    onOpenPresentation: (PresentationTopic) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var activeTab by remember { mutableStateOf(ExplorerQuickTab.NONE) }

    val cleanQuery = query.trim().lowercase()
    val isShowingResults = cleanQuery.isNotEmpty() || activeTab != ExplorerQuickTab.NONE

    val matchedUnsurs = remember(data.unsurScores, cleanQuery, activeTab) {
        val base = when (activeTab) {
            ExplorerQuickTab.TOP -> data.unsurScores.sortedByDescending { it.ikmScore }.take(4)
            ExplorerQuickTab.FOCUS -> data.unsurScores.sortedBy { it.ikmScore }.take(4)
            ExplorerQuickTab.UNITS -> emptyList()
            ExplorerQuickTab.NONE -> data.unsurScores
        }
        if (cleanQuery.isEmpty()) {
            base
        } else {
            data.unsurScores.filter { u ->
                u.code.lowercase().contains(cleanQuery) ||
                    u.publicLabel.lowercase().contains(cleanQuery) ||
                    u.label.lowercase().contains(cleanQuery)
            }
        }
    }

    val matchedUnits = remember(data.unitHighlights, cleanQuery, activeTab) {
        if (cleanQuery.isEmpty() && activeTab != ExplorerQuickTab.UNITS) {
            emptyList()
        } else if (cleanQuery.isEmpty()) {
            data.unitHighlights
        } else {
            data.unitHighlights.filter { it.unit.lowercase().contains(cleanQuery) }
        }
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
                        colors = listOf(JewelIndigoSoft.copy(alpha = 0.35f), Color.White)
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ColorfulIconBadge(
                    spec = JewelIconSpec(
                        Icons.Rounded.Search,
                        JewelIndigo,
                        JewelIndigoSoft,
                        JewelIndigoGlow,
                        "Cari Data"
                    ),
                    boxSize = 38.dp,
                    iconSize = 20.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mode Eksplorasi & Pencarian Data",
                        style = MaterialTheme.typography.titleMedium,
                        color = Navy850,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Cari indikator U1–U9 atau nama poli/unit layanan RSUD Aeramo",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { raw ->
                    query = com.example.security.CyberSecurityGuard.sanitizeUserInput(raw, maxLength = 120)
                },
                placeholder = {
                    Text(
                        text = "Ketik mis. IGD, Biaya, Keramahan, U7...",
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = JewelIndigo
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian", tint = InkMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JewelIndigo,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("explore_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExplorerFilterChip(
                    label = "Skor Tertinggi",
                    icon = Icons.Rounded.EmojiEvents,
                    tint = Emerald600,
                    selected = activeTab == ExplorerQuickTab.TOP,
                    onClick = {
                        activeTab = if (activeTab == ExplorerQuickTab.TOP) ExplorerQuickTab.NONE else ExplorerQuickTab.TOP
                    }
                )
                ExplorerFilterChip(
                    label = "Perlu Fokus",
                    icon = Icons.Rounded.Flag,
                    tint = JewelOrange,
                    selected = activeTab == ExplorerQuickTab.FOCUS,
                    onClick = {
                        activeTab = if (activeTab == ExplorerQuickTab.FOCUS) ExplorerQuickTab.NONE else ExplorerQuickTab.FOCUS
                    }
                )
                ExplorerFilterChip(
                    label = "Bandingkan Unit",
                    icon = Icons.Rounded.Lightbulb,
                    tint = JewelIndigo,
                    selected = activeTab == ExplorerQuickTab.UNITS,
                    onClick = {
                        activeTab = if (activeTab == ExplorerQuickTab.UNITS) ExplorerQuickTab.NONE else ExplorerQuickTab.UNITS
                    }
                )
                ExplorerFilterChip(
                    label = "Tanya AI Data",
                    icon = Icons.Rounded.AutoAwesome,
                    tint = JewelPink,
                    selected = false,
                    onClick = { onOpenPresentation(PresentationTopic.CUSTOM) }
                )
            }

            AnimatedVisibility(
                visible = isShowingResults,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (matchedUnsurs.isEmpty() && matchedUnits.isEmpty()) {
                        Surface(
                            color = SlateMuted,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Tidak ditemukan indikator atau unit untuk \"$query\". Coba kata kunci seperti \"Waktu\", \"Biaya\", atau \"Poli\".",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        matchedUnsurs.forEach { unsur ->
                            val spec = SisekarJewelIcons.forUnsurCode(unsur.code)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SlateMuted.copy(alpha = 0.65f))
                                    .border(1.dp, SlateBorder, RoundedCornerShape(14.dp))
                                    .clickable { onOpenUnsurDetail(unsur) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ColorfulIconBadge(spec = spec, boxSize = 36.dp, iconSize = 18.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${unsur.code} • ${unsur.publicLabel}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Navy850,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${unsur.satisfiedPct.toInt()}% pasien puas • Ketuk untuk bedah unsur",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    color = spec.containerBg,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = String.format(Locale("id", "ID"), "%.1f", unsur.ikmScore),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = spec.tint,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        matchedUnits.forEach { unit ->
                            val unitSpec = SisekarJewelIcons.forUnitName(unit.unit)
                            val isSel = selectedUnit == unit.unit
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSel) EmeraldSoft.copy(alpha = 0.55f) else Color.White)
                                    .border(
                                        width = if (isSel) 1.5.dp else 1.dp,
                                        color = if (isSel) Emerald600 else SlateBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onSelectUnit(unit.unit) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ColorfulIconBadge(spec = unitSpec, boxSize = 36.dp, iconSize = 18.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = unit.unit,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Navy850,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${unit.responden} responden • Mutu ${unit.mutuGrade} • Ketuk untuk filter",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "IKM ${String.format(Locale("id", "ID"), "%.1f", unit.avgIkm)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Emerald700,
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
private fun ExplorerFilterChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) tint else Color.White,
        shape = RoundedCornerShape(99.dp),
        border = BorderStroke(1.dp, if (selected) tint else tint.copy(alpha = 0.35f)),
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else tint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else Navy800,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
