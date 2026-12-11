package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.PublicShowcaseData
import com.example.ui.theme.Emerald600
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.JewelAmber
import com.example.ui.theme.JewelRose
import com.example.ui.theme.JewelRoseSoft
import com.example.ui.theme.JewelSky
import com.example.ui.theme.JewelSkySoft
import com.example.ui.theme.Navy850
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted
import com.example.ui.viewmodel.DetailModalContent
import com.example.ui.viewmodel.TrendMode
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DetailInfoDialog(
    content: DetailModalContent,
    data: PublicShowcaseData,
    onSelectUnit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val scopeLabel = if (data.unitFilter == "ALL") "Semua Unit Layanan" else data.unitFilter

    val (subtitle, title) = when (content) {
        is DetailModalContent.UnsurDetail -> "Detail Unsur Pelayanan • ${content.unsur.code}" to content.unsur.publicLabel
        is DetailModalContent.TrendDetail -> {
            val modeTxt = if (content.mode == TrendMode.MONTHLY) "Bulanan" else "Mingguan"
            "Detail Tren $modeTxt" to content.point.label
        }
        is DetailModalContent.KpiDetail -> when (content.kpiType) {
            "ikm" -> "Standar Nasional IKM" to "Indeks Kepuasan Masyarakat"
            "kepuasan" -> "Detail KPI Kepuasan" to "Tingkat Kepuasan Pasien"
            "topUnit" -> "Detail Unit Unggulan" to "Peringkat Unit Layanan Favorit"
            else -> "Detail KPI Perilaku Staf" to "Indeks Keramahan Tenaga Medis"
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp)),
            color = Color.White,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Navy850)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = subtitle.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Gold400,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup detail",
                            tint = Color.White
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(Gold500)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (content) {
                        is DetailModalContent.UnsurDetail -> {
                            val u = content.unsur
                            val sorted = data.unsurScores.sortedByDescending { it.ikmScore }
                            val rank = sorted.indexOfFirst { it.code == u.code } + 1
                            val diff = u.ikmScore - data.avgIkm
                            val spec = SisekarJewelIcons.forUnsurCode(u.code)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ColorfulIconBadge(spec = spec, boxSize = 40.dp, iconSize = 20.dp)
                                Column {
                                    Text("Indikator Resmi PermenPAN-RB", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                    Text(u.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Navy850)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetricMiniTile(
                                    label = "Nilai IKM",
                                    value = String.format(Locale("id", "ID"), "%.2f", u.ikmScore),
                                    bg = SlateMuted,
                                    accent = Navy850,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricMiniTile(
                                    label = "Skor (/4)",
                                    value = String.format(Locale("id", "ID"), "%.2f", u.avgScore),
                                    bg = EmeraldSoft,
                                    accent = Emerald600,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricMiniTile(
                                    label = "Pasien Puas",
                                    value = "${u.satisfiedPct.toInt()}%",
                                    bg = GoldSoft,
                                    accent = JewelAmber,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Surface(
                                color = SlateMuted,
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Peringkat Internal: #$rank dari ${data.unsurScores.size} unsur pada $scopeLabel.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Selisih terhadap IKM Gabungan (${String.format(Locale("id", "ID"), "%.2f", data.avgIkm)}): ${if (diff >= 0) "+" else ""}${String.format(Locale("id", "ID"), "%.2f", diff)} poin.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (diff >= 0) Emerald600 else JewelAmber,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Basis Data: ${NumberFormat.getIntegerInstance(Locale("id", "ID")).format(data.totalResponden)} responden terverifikasi (Zero PII).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                }
                            }
                        }

                        is DetailModalContent.TrendDetail -> {
                            val pt = content.point
                            val prev = content.previous
                            val grade = when {
                                pt.avgIkm >= 88.31 -> "A (Sangat Baik)"
                                pt.avgIkm >= 76.61 -> "B (Baik)"
                                pt.avgIkm >= 65.0 -> "C (Kurang Baik)"
                                else -> "D (Tidak Baik)"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetricMiniTile(
                                    label = "Skor IKM Periode",
                                    value = String.format(Locale("id", "ID"), "%.2f", pt.avgIkm),
                                    bg = Navy850,
                                    accent = Color.White,
                                    labelColor = Gold400,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricMiniTile(
                                    label = "Volume Responden",
                                    value = "${pt.responden}",
                                    bg = EmeraldSoft,
                                    accent = Emerald600,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Surface(
                                color = SlateMuted,
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Kategori Mutu Periode: Mutu $grade", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Navy850)
                                    if (prev != null) {
                                        val delta = pt.avgIkm - prev.avgIkm
                                        Text(
                                            text = "Perbandingan vs ${prev.label} (${String.format(Locale("id", "ID"), "%.2f", prev.avgIkm)}): ${if (delta >= 0) "+" else ""}${String.format(Locale("id", "ID"), "%.2f", delta)} poin IKM.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (delta >= 0) Emerald600 else JewelAmber,
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else {
                                        Text(
                                            text = "Titik awal periode historis yang tersedia pada grafik tren ini.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted
                                        )
                                    }
                                    Text("Cakupan Unit: $scopeLabel", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                }
                            }
                        }

                        is DetailModalContent.KpiDetail -> {
                            when (content.kpiType) {
                                "ikm" -> {
                                    Surface(
                                        color = SlateMuted,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("Cakupan: $scopeLabel", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                                Text(
                                                    text = "IKM ${String.format(Locale("id", "ID"), "%.2f", data.avgIkm)} / 100",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = Navy850
                                                )
                                            }
                                            Surface(color = EmeraldSoft, shape = RoundedCornerShape(10.dp)) {
                                                Text(
                                                    text = "Mutu ${data.mutuGrade} (${data.mutuLabel})",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Emerald600,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                    GradeScaleRow("Mutu A (Sangat Baik)", "88,31 – 100", data.mutuGrade == "A", EmeraldSoft, Emerald600)
                                    GradeScaleRow("Mutu B (Baik)", "76,61 – 88,30", data.mutuGrade == "B", JewelSkySoft, JewelSky)
                                    GradeScaleRow("Mutu C (Kurang Baik)", "65,00 – 76,60", data.mutuGrade == "C", GoldSoft, JewelAmber)
                                    GradeScaleRow("Mutu D (Tidak Baik)", "25,00 – 64,99", data.mutuGrade == "D", JewelRoseSoft, JewelRose)
                                }

                                "kepuasan" -> {
                                    MetricMiniTile(
                                        label = "Pasien Menyatakan Puas / Sangat Puas (${data.totalResponden} responden)",
                                        value = "${data.kepuasanRate.toInt()}%",
                                        bg = EmeraldSoft,
                                        accent = Emerald600,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    data.top3Highlights.forEachIndexed { idx, item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(SlateMuted)
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("#${idx + 1} ${item.publicLabel}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Navy850)
                                            Text("${item.satisfiedPct.toInt()}% Puas", style = MaterialTheme.typography.labelLarge, color = Emerald600)
                                        }
                                    }
                                }

                                "topUnit" -> {
                                    if (data.unitHighlights.isEmpty()) {
                                        Text("Belum ada data pemeringkatan unit.", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                                    } else {
                                        data.unitHighlights.take(6).forEachIndexed { idx, unit ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(SlateMuted)
                                                    .border(1.dp, SlateBorder, RoundedCornerShape(12.dp))
                                                    .clickable {
                                                        onDismiss()
                                                        onSelectUnit(unit.unit)
                                                    }
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("#${idx + 1} ${unit.unit}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Navy850)
                                                    Text("${unit.responden} responden • Ketuk untuk filter", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                                }
                                                Text(
                                                    text = "IKM ${String.format(Locale("id", "ID"), "%.2f", unit.avgIkm)}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = Emerald600
                                                )
                                            }
                                        }
                                    }
                                }

                                else -> {
                                    val q7 = data.unsurScores.find { it.key == "q7" || it.code == "U7" }
                                    MetricMiniTile(
                                        label = "Apresiasi Sikap Ramah, Sopan & Empati Petugas Medis",
                                        value = "${data.keramahanRate.toInt()}%",
                                        bg = JewelSkySoft,
                                        accent = JewelSky,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (q7 != null) {
                                        Surface(
                                            color = SlateMuted,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text("Unsur: ${q7.code} — ${q7.label}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Navy850)
                                                Text("Skor: ${String.format(Locale("id", "ID"), "%.2f", q7.avgScore)} / 4.00 (IKM: ${String.format(Locale("id", "ID"), "%.2f", q7.ikmScore)})", style = MaterialTheme.typography.bodySmall, color = InkMuted)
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
    }
}

@Composable
private fun MetricMiniTile(
    label: String,
    value: String,
    bg: Color,
    accent: Color,
    modifier: Modifier = Modifier,
    labelColor: Color = InkMuted
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = accent,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun GradeScaleRow(
    title: String,
    range: String,
    isActive: Boolean,
    activeBg: Color,
    activeTint: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) activeBg else Color.White)
            .border(1.dp, if (isActive) activeTint else SlateBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (isActive) activeTint else InkPrimary
        )
        Text(
            text = range,
            style = MaterialTheme.typography.labelMedium,
            color = if (isActive) activeTint else InkMuted
        )
    }
}
