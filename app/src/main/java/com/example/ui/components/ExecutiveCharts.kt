package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TrendPoint
import com.example.data.model.UnsurScore
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.InkMuted
import com.example.ui.theme.Navy850
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun UnsurBarChartList(
    unsurs: List<UnsurScore>,
    onUnsurClick: (UnsurScore) -> Unit,
    modifier: Modifier = Modifier
) {
    if (unsurs.isEmpty()) {
        EmptyChartHint("Belum ada skor 9 unsur layanan untuk ditampilkan.", modifier)
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        unsurs.forEach { unsur ->
            val iconSpec = SisekarJewelIcons.forUnsurCode(unsur.code)
            val pct = (unsur.ikmScore / 100.0).toFloat().coerceIn(0f, 1f)
            val animatedPct by animateFloatAsState(
                targetValue = pct,
                animationSpec = tween(durationMillis = 700),
                label = "bar_${unsur.code}"
            )
            val barColor = when {
                unsur.ikmScore >= 88.31 -> Emerald600
                unsur.ikmScore >= 76.61 -> Navy850
                else -> Gold500
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SlateMuted.copy(alpha = 0.65f))
                    .border(1.dp, SlateBorder, RoundedCornerShape(14.dp))
                    .clickable { onUnsurClick(unsur) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        ColorfulIconBadge(
                            spec = iconSpec,
                            boxSize = 30.dp,
                            iconSize = 16.dp,
                            cornerRadius = 9.dp
                        )
                        Text(
                            text = "${unsur.code} • ${unsur.publicLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Navy850,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = String.format(Locale("id", "ID"), "%.1f", unsur.ikmScore),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = barColor
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFFE2E8F0))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedPct)
                            .height(8.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(barColor)
                    )
                }
            }
        }
    }
}

@Composable
fun UnsurRadarChart(
    unsurs: List<UnsurScore>,
    onUnsurClick: (UnsurScore) -> Unit,
    modifier: Modifier = Modifier
) {
    if (unsurs.isEmpty()) {
        EmptyChartHint("Belum ada skor 9 unsur layanan untuk grafik radar.", modifier)
        return
    }

    val count = unsurs.size
    var vertexOffsets by remember(unsurs) { mutableStateOf<List<Offset>>(emptyList()) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp),
            contentAlignment = Alignment.Center
        ) {
            val density = LocalDensity.current
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .pointerInput(unsurs) {
                        detectTapGestures { tapOffset ->
                            val hitIdx = vertexOffsets.indexOfFirst { pt ->
                                hypot(tapOffset.x - pt.x, tapOffset.y - pt.y) < with(density) { 26.dp.toPx() }
                            }
                            if (hitIdx in unsurs.indices) {
                                onUnsurClick(unsurs[hitIdx])
                            }
                        }
                    }
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val radius = size.minDimension * 0.36f
                val angleStep = (2.0 * PI / count).toFloat()
                val startAngle = (-PI / 2.0).toFloat()

                // 4 concentric polygonal rings (1..4)
                for (ring in 1..4) {
                    val r = radius * (ring / 4f)
                    val ringPath = Path()
                    for (i in 0 until count) {
                        val a = startAngle + i * angleStep
                        val x = cx + r * cos(a)
                        val y = cy + r * sin(a)
                        if (i == 0) ringPath.moveTo(x, y) else ringPath.lineTo(x, y)
                    }
                    ringPath.close()
                    drawPath(
                        path = ringPath,
                        color = SlateBorder,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }

                // Axis spokes
                for (i in 0 until count) {
                    val a = startAngle + i * angleStep
                    drawLine(
                        color = SlateBorder,
                        start = Offset(cx, cy),
                        end = Offset(cx + radius * cos(a), cy + radius * sin(a)),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Data polygon
                val points = mutableListOf<Offset>()
                val dataPath = Path()
                unsurs.forEachIndexed { i, unsur ->
                    val ratio = (unsur.avgScore / 4.0).toFloat().coerceIn(0.1f, 1f)
                    val r = radius * ratio
                    val a = startAngle + i * angleStep
                    val x = cx + r * cos(a)
                    val y = cy + r * sin(a)
                    points.add(Offset(x, y))
                    if (i == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
                }
                dataPath.close()
                vertexOffsets = points

                drawPath(
                    path = dataPath,
                    color = Emerald600.copy(alpha = 0.24f)
                )
                drawPath(
                    path = dataPath,
                    color = Emerald600,
                    style = Stroke(width = 2.5.dp.toPx(), join = StrokeJoin.Round)
                )

                // Vertex jewel dots
                points.forEachIndexed { idx, pt ->
                    val dotColor = SisekarJewelIcons.forUnsurCode(unsurs[idx].code).tint
                    drawCircle(color = Gold400, radius = 6.dp.toPx(), center = pt)
                    drawCircle(color = dotColor, radius = 4.dp.toPx(), center = pt)
                }
            }
        }

        // Clickable colorful U1..U9 chip legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            unsurs.take(5).forEach { unsur ->
                RadarChip(unsur = unsur, onClick = { onUnsurClick(unsur) }, modifier = Modifier.weight(1f))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            unsurs.drop(5).forEach { unsur ->
                RadarChip(unsur = unsur, onClick = { onUnsurClick(unsur) }, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RadarChip(
    unsur: UnsurScore,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = SisekarJewelIcons.forUnsurCode(unsur.code)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(spec.containerBg)
            .border(1.dp, spec.tint.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = unsur.code,
            style = MaterialTheme.typography.labelSmall,
            color = spec.tint,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = String.format(Locale("id", "ID"), "%.2f", unsur.avgScore),
            style = MaterialTheme.typography.labelSmall,
            color = Navy850,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TrendAreaChart(
    points: List<TrendPoint>,
    onPointClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        EmptyChartHint("Belum cukup data historis untuk menampilkan grafik tren pada unit ini.", modifier)
        return
    }

    var nodeOffsets by remember(points) { mutableStateOf<List<Offset>>(emptyList()) }
    var selectedIdx by remember(points) { mutableStateOf(points.lastIndex) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val density = LocalDensity.current
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .pointerInput(points) {
                    detectTapGestures { tap ->
                        val hit = nodeOffsets.indexOfFirst { pt ->
                            hypot(tap.x - pt.x, tap.y - pt.y) < with(density) { 28.dp.toPx() }
                        }
                        if (hit in points.indices) {
                            selectedIdx = hit
                            onPointClick(hit)
                        }
                    }
                }
        ) {
            val leftPad = 16.dp.toPx()
            val rightPad = 16.dp.toPx()
            val topPad = 18.dp.toPx()
            val bottomPad = 16.dp.toPx()
            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            val minY = 55.0
            val maxY = 100.0

            // Horizontal reference lines (60, 75, 88.31 Mutu A, 100)
            listOf(60.0, 75.0, 88.31, 100.0).forEach { ref ->
                val y = topPad + chartH * (1f - ((ref - minY) / (maxY - minY)).toFloat())
                val isMutuA = ref == 88.31
                drawLine(
                    color = if (isMutuA) Gold500.copy(alpha = 0.55f) else SlateBorder,
                    start = Offset(leftPad, y),
                    end = Offset(size.width - rightPad, y),
                    strokeWidth = if (isMutuA) 1.5.dp.toPx() else 1.dp.toPx()
                )
            }

            val coords = points.mapIndexed { idx, p ->
                val x = if (points.size == 1) {
                    leftPad + chartW / 2f
                } else {
                    leftPad + chartW * (idx.toFloat() / (points.size - 1).toFloat())
                }
                val normY = ((p.avgIkm.coerceIn(minY, maxY) - minY) / (maxY - minY)).toFloat()
                val y = topPad + chartH * (1f - normY)
                Offset(x, y)
            }
            nodeOffsets = coords

            if (coords.size >= 2) {
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 0 until coords.size - 1) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val midX = (p0.x + p1.x) / 2f
                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, topPad + chartH)
                    lineTo(coords.first().x, topPad + chartH)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Emerald600.copy(alpha = 0.34f), Color.Transparent),
                        startY = topPad,
                        endY = topPad + chartH
                    )
                )

                drawPath(
                    path = linePath,
                    color = Navy850,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            coords.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIdx
                if (isSelected) {
                    drawCircle(color = Gold400.copy(alpha = 0.45f), radius = 11.dp.toPx(), center = pt)
                }
                drawCircle(color = Color.White, radius = 6.5.dp.toPx(), center = pt)
                drawCircle(
                    color = if (isSelected) Gold500 else Emerald600,
                    radius = 4.5.dp.toPx(),
                    center = pt
                )
            }
        }

        // Period Labels Row (tappable)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEachIndexed { idx, pt ->
                val isSel = idx == selectedIdx
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) Emerald600.copy(alpha = 0.1f) else Color.Transparent)
                        .clickable {
                            selectedIdx = idx
                            onPointClick(idx)
                        }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSel) Navy850 else InkMuted,
                        fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = String.format(Locale("id", "ID"), "%.1f", pt.avgIkm),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSel) Emerald600 else InkMuted,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyChartHint(message: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SlateMuted)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            textAlign = TextAlign.Center
        )
    }
}
