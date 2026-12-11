package com.example.ui.components

import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.PresentationTopic
import com.example.data.model.PublicAiAnalysisResult
import com.example.data.model.PublicShowcaseData
import com.example.data.remote.SisekarNetworkClient
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.JewelAmber
import com.example.ui.theme.JewelSky
import com.example.ui.theme.JewelSkyGlow
import com.example.ui.theme.JewelSkySoft
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy850
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

private const val SCENE_DURATION_MS = 6500L

@Composable
fun PresentationPlayerDialog(
    showcaseData: PublicShowcaseData,
    analysisResult: PublicAiAnalysisResult?,
    activeTopic: PresentationTopic,
    isAnalyzing: Boolean,
    customHeroImageUrl: String,
    onSelectTopic: (PresentationTopic) -> Unit,
    onSubmitCustomQuestion: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var sceneIdx by remember(activeTopic) { mutableIntStateOf(if (activeTopic == PresentationTopic.PROMO) 3 else 0) }
    var isPlaying by remember { mutableStateOf(true) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var voiceEnabled by remember { mutableStateOf(false) }
    var customInput by remember { mutableStateOf("") }

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
            }
        }
        engine.language = Locale("id", "ID")
        engine.setSpeechRate(1.02f)
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    // Scene narrative speech helper
    val speechTextForScene = remember(analysisResult, sceneIdx, showcaseData) {
        val m = analysisResult?.metricsSnapshot
        val strengths = analysisResult?.strengths.orEmpty()
        val recs = analysisResult?.recommendations.orEmpty()
        when (sceneIdx) {
            0 -> "${analysisResult?.headline.orEmpty()}. ${analysisResult?.narrative.orEmpty()}"
            1 -> "Kekuatan utama pelayanan RSUD Aeramo. ${strengths.joinToString(". ")}"
            2 -> "Langkah strategis menuju Mutu A. ${recs.joinToString(". ")}"
            else -> "RSUD Aeramo, kebanggaan masyarakat Kabupaten Nagekeo. Kepuasan pasien ${m?.kepuasanRate?.toInt() ?: showcaseData.kepuasanRate.toInt()} persen dan keramahan tenaga medis ${m?.keramahanRate?.toInt() ?: showcaseData.keramahanRate.toInt()} persen."
        }
    }

    LaunchedEffect(voiceEnabled, sceneIdx, ttsReady, analysisResult) {
        if (voiceEnabled && ttsReady) {
            tts?.speak(speechTextForScene, TextToSpeech.QUEUE_FLUSH, null, "scene_$sceneIdx")
        } else if (!voiceEnabled) {
            tts?.stop()
        }
    }

    LaunchedEffect(isPlaying, sceneIdx, analysisResult) {
        if (!isPlaying) return@LaunchedEffect
        elapsedMs = 0L
        while (isPlaying && elapsedMs < SCENE_DURATION_MS) {
            delay(50L)
            elapsedMs += 50L
        }
        if (isPlaying) {
            sceneIdx = (sceneIdx + 1) % 4
        }
    }

    val scopeLabel = if (showcaseData.unitFilter == "ALL") "Semua Unit Layanan" else showcaseData.unitFilter

    Dialog(
        onDismissRequest = {
            tts?.stop()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(26.dp))
                .border(1.5.dp, Gold500.copy(alpha = 0.55f), RoundedCornerShape(26.dp)),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Dark Video Presentation Stage
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Navy950, Navy850, Navy800)
                            )
                        )
                ) {
                    // 4-Scene Segmented Progress Bars
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (i in 0 until 4) {
                            val progress = when {
                                i < sceneIdx -> 1f
                                i == sceneIdx -> (elapsedMs.toFloat() / SCENE_DURATION_MS.toFloat()).coerceIn(0f, 1f)
                                else -> 0f
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .clickable {
                                        sceneIdx = i
                                        elapsedMs = 0L
                                    }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(progress)
                                        .background(Gold500)
                                )
                            }
                        }
                    }

                    // Top Presenter Info + Close
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(Emerald300)
                            )
                            Text(
                                text = "PAPARAN EKSEKUTIF & PROMOSI",
                                style = MaterialTheme.typography.labelSmall,
                                color = Gold400,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Adegan ${sceneIdx + 1} / 4",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCBD5E1)
                            )
                            IconButton(
                                onClick = {
                                    tts?.stop()
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Tutup paparan", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Presenter Avatar + Animated Slide Stage
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PresenterKenBurnsAvatar(
                                customHeroImageUrl = customHeroImageUrl,
                                scopeLabel = scopeLabel,
                                isPlaying = isPlaying
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = analysisResult?.mode ?: "Smart Engine SISEKAR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Emerald300,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = analysisResult?.headline ?: "Menyiapkan Paparan...",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Animated Slide Content
                        if (isAnalyzing) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(155.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Gold400)
                            }
                        } else {
                            AnimatedContent(
                                targetState = sceneIdx,
                                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) },
                                label = "video_scene"
                            ) { currentScene ->
                                VideoSceneCard(
                                    scene = currentScene,
                                    showcaseData = showcaseData,
                                    result = analysisResult
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Video Transport Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.3f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    sceneIdx = (sceneIdx + 3) % 4
                                    elapsedMs = 0L
                                },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                            ) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Adegan sebelumnya", tint = Color.White)
                            }

                            Button(
                                onClick = { isPlaying = !isPlaying },
                                colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Navy900),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPlaying) "Jeda" else "Putar", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                            }

                            IconButton(
                                onClick = {
                                    sceneIdx = (sceneIdx + 1) % 4
                                    elapsedMs = 0L
                                },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Adegan berikutnya", tint = Color.White)
                            }
                        }

                        Surface(
                            color = if (voiceEnabled) Emerald500.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (voiceEnabled) Emerald300 else Color.White.copy(alpha = 0.16f)
                            ),
                            modifier = Modifier.clickable { voiceEnabled = !voiceEnabled }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (voiceEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                    contentDescription = "Suara Narator",
                                    tint = if (voiceEnabled) Emerald300 else Color(0xFFCBD5E1),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (voiceEnabled) "Narator: Aktif" else "Narator: Mati",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Colorful Topic Chips Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateMuted)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TopicChip(
                        label = "Ringkasan Pimpinan",
                        icon = Icons.Rounded.Insights,
                        selected = activeTopic == PresentationTopic.EXECUTIVE,
                        activeBg = Navy850,
                        activeText = Color.White,
                        idleBg = Color.White,
                        idleText = Navy850,
                        onClick = { onSelectTopic(PresentationTopic.EXECUTIVE) }
                    )
                    TopicChip(
                        label = "Promosi Nagekeo",
                        icon = Icons.Rounded.Campaign,
                        selected = activeTopic == PresentationTopic.PROMO,
                        activeBg = Emerald600,
                        activeText = Color.White,
                        idleBg = EmeraldSoft,
                        idleText = Emerald600,
                        onClick = { onSelectTopic(PresentationTopic.PROMO) }
                    )
                    TopicChip(
                        label = "Strategi Mutu A",
                        icon = Icons.Rounded.RocketLaunch,
                        selected = activeTopic == PresentationTopic.IMPROVEMENT,
                        activeBg = JewelSky,
                        activeText = Color.White,
                        idleBg = JewelSkySoft,
                        idleText = JewelSky,
                        onClick = { onSelectTopic(PresentationTopic.IMPROVEMENT) }
                    )
                    TopicChip(
                        label = "Evaluasi Unit",
                        icon = Icons.Rounded.EmojiEvents,
                        selected = activeTopic == PresentationTopic.UNITS,
                        activeBg = JewelAmber,
                        activeText = Color.White,
                        idleBg = GoldSoft,
                        idleText = JewelAmber,
                        onClick = { onSelectTopic(PresentationTopic.UNITS) }
                    )
                }

                // Detailed Narrative & Strengths / Recommendations
                if (analysisResult != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = Navy850.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Navy850.copy(alpha = 0.14f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(analysisResult.headline, style = MaterialTheme.typography.titleMedium, color = Navy850)
                                Text(analysisResult.narrative, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                            }
                        }

                        if (analysisResult.strengths.isNotEmpty()) {
                            Text("Kekuatan Utama", style = MaterialTheme.typography.labelMedium, color = Emerald600)
                            analysisResult.strengths.forEach { s ->
                                Surface(
                                    color = EmeraldSoft.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "✓  $s",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkPrimary,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }

                        if (analysisResult.recommendations.isNotEmpty()) {
                            Text("Rekomendasi & Promosi", style = MaterialTheme.typography.labelMedium, color = JewelAmber)
                            analysisResult.recommendations.forEach { r ->
                                Surface(
                                    color = GoldSoft.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "➜  $r",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkPrimary,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Custom Question Input Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateMuted)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = { raw ->
                            customInput = com.example.security.CyberSecurityGuard.sanitizeUserInput(raw, maxLength = 220)
                        },
                        placeholder = { Text("Tanya biaya, fasilitas U8, unit terbaik...", style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("presentation_custom_input")
                    )
                    Button(
                        onClick = {
                            val q = com.example.security.CyberSecurityGuard.sanitizeUserInput(customInput, maxLength = 220)
                            if (q.isNotEmpty()) {
                                customInput = q
                                onSubmitCustomQuestion(q)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Navy900),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Kirim pertanyaan", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PresenterKenBurnsAvatar(
    customHeroImageUrl: String,
    scopeLabel: String,
    isPlaying: Boolean
) {
    val infinite = rememberInfiniteTransition(label = "ken_burns")
    val zoom by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kb_zoom"
    )
    val eqAnim by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq_wave"
    )

    val resolvedUrl = SisekarNetworkClient.normalizeDriveImageUrl(customHeroImageUrl)

    Box(
        modifier = Modifier
            .size(width = 96.dp, height = 148.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, Gold500.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .background(Color(0xFF283B57))
    ) {
        if (resolvedUrl.isNotEmpty()) {
            AsyncImage(
                model = resolvedUrl,
                contentDescription = "Presenter SISEKAR",
                fallback = painterResource(id = R.drawable.img_hero_presenter),
                error = painterResource(id = R.drawable.img_hero_presenter),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(if (isPlaying) zoom else 1f)
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_hero_presenter),
                contentDescription = "Presenter SISEKAR",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(if (isPlaying) zoom else 1f)
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Navy900.copy(alpha = 0.9f))
                    )
                )
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = scopeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.height(12.dp)
            ) {
                listOf(0.8f, 1.0f, 0.6f, 0.9f).forEachIndexed { idx, factor ->
                    val barFrac = if (isPlaying) {
                        val wave = if (idx % 2 == 0) eqAnim else (1.25f - eqAnim)
                        (wave * factor).coerceIn(0.25f, 1f)
                    } else 0.3f
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .fillMaxHeight(barFrac)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Emerald300)
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoSceneCard(
    scene: Int,
    showcaseData: PublicShowcaseData,
    result: PublicAiAnalysisResult?
) {
    val snap = result?.metricsSnapshot
    val ikm = snap?.ikm ?: showcaseData.avgIkm
    val grade = snap?.mutuGrade ?: showcaseData.mutuGrade
    val label = snap?.mutuLabel ?: showcaseData.mutuLabel
    val responden = snap?.responden ?: showcaseData.totalResponden
    val kepuasan = snap?.kepuasanRate ?: showcaseData.kepuasanRate
    val keramahan = snap?.keramahanRate ?: showcaseData.keramahanRate
    val topUnitName = snap?.topUnitName ?: showcaseData.topUnit?.unit ?: "-"
    val topUnitIkm = snap?.topUnitIkm ?: showcaseData.topUnit?.avgIkm ?: 0.0

    val animIkm by animateFloatAsState(
        targetValue = ikm.toFloat(),
        animationSpec = tween(durationMillis = 850),
        label = "anim_ikm"
    )

    Surface(
        color = Color.White.copy(alpha = 0.09f),
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (scene) {
                0 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ADEGAN 1 • SOROTAN UTAMA", style = MaterialTheme.typography.labelSmall, color = Gold400, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "${NumberFormat.getIntegerInstance(Locale("id", "ID")).format(responden)} Responden",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald300
                        )
                    }
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = String.format(Locale("id", "ID"), "%.2f", animIkm),
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White
                        )
                        Surface(
                            color = Emerald500.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Text(
                                text = "MUTU $grade ($label)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Emerald300,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((ikm / 100.0).toFloat().coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(Brush.horizontalGradient(listOf(Emerald300, Gold400)))
                        )
                    }
                    Text(
                        text = result?.narrative ?: showcaseData.sekarInsight,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE2E8F0)
                    )
                }

                1 -> {
                    Text("ADEGAN 2 • BUKTI KEPUASAN MASYARAKAT", style = MaterialTheme.typography.labelSmall, color = Emerald300, fontWeight = FontWeight.ExtraBold)
                    val items = result?.strengths.orEmpty().ifEmpty {
                        listOf("Pelayanan prima berstandar PermenPAN-RB No. 14/2017.")
                    }
                    items.take(3).forEach { st ->
                        Surface(
                            color = Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Emerald300.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "✓  $st",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                    }
                }

                2 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ADEGAN 3 • LANGKAH STRATEGIS MUTU", style = MaterialTheme.typography.labelSmall, color = JewelSkyGlow, fontWeight = FontWeight.ExtraBold)
                        if (topUnitName != "-") {
                            Text(
                                text = "Favorit: $topUnitName (${String.format(Locale("id", "ID"), "%.1f", topUnitIkm)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = Gold400,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    val recs = result?.recommendations.orEmpty().ifEmpty {
                        listOf("Teruskan inovasi layanan digital dan kenyamanan fasilitas pasien.")
                    }
                    recs.take(3).forEach { rc ->
                        Surface(
                            color = Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Gold400.copy(alpha = 0.38f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "➜  $rc",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFF1F5F9),
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                    }
                }

                else -> {
                    Surface(color = Gold500, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "ADEGAN 4 • PROMOSI RSUD AERAMO NAGEKEO",
                            style = MaterialTheme.typography.labelSmall,
                            color = Navy900,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "Melayani dengan Hati, Kebanggaan Masyarakat Nagekeo",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PromoTile("${kepuasan.toInt()}%", "Pasien Puas", Emerald300, Modifier.weight(1f))
                        PromoTile("${keramahan.toInt()}%", "Staf Ramah", Gold400, Modifier.weight(1f))
                        PromoTile("$responden", "Suara Nyata", JewelSkyGlow, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PromoTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = accent, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFE2E8F0))
    }
}

@Composable
private fun TopicChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    activeBg: Color,
    activeText: Color,
    idleBg: Color,
    idleText: Color,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) activeBg else idleBg,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) activeBg else SlateBorder),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) activeText else idleText,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) activeText else idleText,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
