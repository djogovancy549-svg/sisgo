package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald600
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.Gold400
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.JewelAmber
import com.example.ui.theme.JewelAmberSoft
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

data class JewelIconSpec(
    val icon: ImageVector,
    val tint: Color,
    val containerBg: Color,
    val borderGlow: Color,
    val contentDescription: String,
    val discoveryTitle: String = contentDescription,
    val discoveryHint: String = "Ketuk untuk melihat data terkait."
)

object SisekarJewelIcons {

    val orbitIcons: List<JewelIconSpec> = listOf(
        JewelIconSpec(
            Icons.Rounded.MedicalServices,
            JewelSkyGlow,
            Color(0xAA0C2242),
            JewelSkyGlow,
            "Layanan Medis",
            "Mutu Pelayanan Medis",
            "Lihat penilaian keahlian dokter, perawat, dan kejelasan informasi medis."
        ),
        JewelIconSpec(
            Icons.Rounded.Favorite,
            JewelRoseGlow,
            Color(0xAA2D0E26),
            JewelRoseGlow,
            "Kepedulian Pasien",
            "Indeks Keramahan & Empati",
            "Ukur seberapa ramah dan santun petugas dalam melayani masyarakat Nagekeo."
        ),
        JewelIconSpec(
            Icons.Rounded.EmojiEvents,
            Gold400,
            Color(0xAA2E2208),
            Gold400,
            "Unit Terbaik",
            "Unit Layanan Unggulan",
            "Temukan instalasi atau poliklinik dengan skor kepuasan tertinggi."
        ),
        JewelIconSpec(
            Icons.Rounded.LocalHospital,
            Emerald300,
            Color(0xAA072B23),
            Emerald300,
            "RSUD Aeramo",
            "Fasilitas & Kenyamanan",
            "Cek kepuasan pasien terhadap sarana, prasarana, dan kebersihan ruang."
        ),
        JewelIconSpec(
            Icons.Rounded.BarChart,
            JewelVioletGlow,
            Color(0xAA1F153E),
            JewelVioletGlow,
            "Statistik IKM",
            "Grafik 9 Unsur & Radar",
            "Eksplorasi performa U1–U9 melalui diagram batang dan jaring radar."
        ),
        JewelIconSpec(
            Icons.Rounded.MonitorHeart,
            JewelPinkGlow,
            Color(0xAA2C0F29),
            JewelPinkGlow,
            "Denyut Layanan",
            "Tren Peningkatan Mutu",
            "Amati pergerakan IKM dari bulan ke bulan maupun pekan ke pekan."
        ),
        JewelIconSpec(
            Icons.Rounded.Shield,
            JewelOrangeGlow,
            Color(0xAA2E180B),
            JewelOrangeGlow,
            "Zero PII",
            "Privasi Mutlak Terjaga",
            "Seluruh data diolah tanpa nama pasien atau identitas pribadi."
        ),
        JewelIconSpec(
            Icons.Rounded.AutoAwesome,
            JewelTealGlow,
            Color(0xAA092938),
            JewelTealGlow,
            "Paparan Cerdas",
            "Presentasi & Narator Suara",
            "Putar paparan eksekutif interaktif lengkap dengan tanya-jawab analisis."
        )
    )

    val heroFloatingDecorations: List<JewelIconSpec> = listOf(
        JewelIconSpec(Icons.Rounded.MedicalServices, JewelSkyGlow, Color(0x220284C7), JewelSkyGlow, "Medis"),
        JewelIconSpec(Icons.Rounded.LocalHospital, Emerald300, Color(0x2210B981), Emerald300, "RSUD"),
        JewelIconSpec(Icons.Rounded.Star, Gold400, Color(0x22FBBF24), Gold400, "Mutu"),
        JewelIconSpec(Icons.Rounded.Favorite, JewelRoseGlow, Color(0x22FB7185), JewelRoseGlow, "Empati"),
        JewelIconSpec(Icons.Rounded.Radar, JewelVioletGlow, Color(0x22A78BFA), JewelVioletGlow, "Radar"),
        JewelIconSpec(Icons.Rounded.Shield, JewelOrangeGlow, Color(0x22FB923C), JewelOrangeGlow, "Privasi"),
        JewelIconSpec(Icons.Rounded.MonitorHeart, JewelPinkGlow, Color(0x22F472B6), JewelPinkGlow, "Tren"),
        JewelIconSpec(Icons.Rounded.Speed, JewelTealGlow, Color(0x2222D3EE), JewelTealGlow, "Cepat"),
        JewelIconSpec(Icons.Rounded.Lightbulb, Gold400, Color(0x22D4AF37), Gold400, "Wawasan"),
        JewelIconSpec(Icons.Rounded.VerifiedUser, Emerald300, Color(0x2234D399), Emerald300, "Terverifikasi")
    )

    fun forUnsurCode(code: String): JewelIconSpec = when (code.uppercase()) {
        "U1" -> JewelIconSpec(Icons.Rounded.Description, JewelSky, JewelSkySoft, JewelSkyGlow, "Persyaratan")
        "U2" -> JewelIconSpec(Icons.Rounded.Route, JewelViolet, JewelVioletSoft, JewelVioletGlow, "Prosedur")
        "U3" -> JewelIconSpec(Icons.Rounded.Schedule, JewelOrange, JewelOrangeSoft, JewelOrangeGlow, "Kecepatan Waktu")
        "U4" -> JewelIconSpec(Icons.Rounded.Payments, Emerald600, EmeraldSoft, Emerald300, "Biaya dan Tarif")
        "U5" -> JewelIconSpec(Icons.Rounded.VerifiedUser, JewelTeal, JewelTealSoft, JewelTealGlow, "Kompetensi Nakes")
        "U6" -> JewelIconSpec(Icons.Rounded.MedicalServices, JewelIndigo, JewelIndigoSoft, JewelIndigoGlow, "Informasi Medis")
        "U7" -> JewelIconSpec(Icons.Rounded.VolunteerActivism, JewelRose, JewelRoseSoft, JewelRoseGlow, "Keramahan Staf")
        "U8" -> JewelIconSpec(Icons.Rounded.LocalHospital, JewelAmber, JewelAmberSoft, Gold400, "Sarana Prasarana")
        "U9" -> JewelIconSpec(Icons.Rounded.SupportAgent, JewelPink, JewelPinkSoft, JewelPinkGlow, "Penanganan Aduan")
        else -> JewelIconSpec(Icons.Rounded.Star, JewelAmber, GoldSoft, Gold400, "Unsur Pelayanan")
    }

    fun forUnitName(unitName: String): JewelIconSpec {
        val u = unitName.lowercase()
        return when {
            u == "all" || u.contains("semua") ->
                JewelIconSpec(Icons.Rounded.Explore, JewelIndigo, JewelIndigoSoft, JewelIndigoGlow, "Semua Unit")
            u.contains("igd") || u.contains("gawat") || u.contains("darurat") ->
                JewelIconSpec(Icons.Rounded.Emergency, JewelRose, JewelRoseSoft, JewelRoseGlow, unitName)
            u.contains("anak") || u.contains("kia") || u.contains("bersalin") || u.contains("kebidanan") ->
                JewelIconSpec(Icons.Rounded.ChildCare, JewelPink, JewelPinkSoft, JewelPinkGlow, unitName)
            u.contains("farmasi") || u.contains("apotek") || u.contains("obat") ->
                JewelIconSpec(Icons.Rounded.LocalPharmacy, Emerald600, EmeraldSoft, Emerald300, unitName)
            u.contains("lab") || u.contains("radiologi") || u.contains("penunjang") ->
                JewelIconSpec(Icons.Rounded.Biotech, JewelViolet, JewelVioletSoft, JewelVioletGlow, unitName)
            u.contains("rawat") || u.contains("inap") || u.contains("bangsal") || u.contains("icu") ->
                JewelIconSpec(Icons.Rounded.Hotel, JewelTeal, JewelTealSoft, JewelTealGlow, unitName)
            u.contains("daftar") || u.contains("loket") || u.contains("kasir") || u.contains("rekam") ->
                JewelIconSpec(Icons.Rounded.Badge, JewelOrange, JewelOrangeSoft, JewelOrangeGlow, unitName)
            u.contains("gigi") || u.contains("tht") || u.contains("mata") || u.contains("bedah") ->
                JewelIconSpec(Icons.Rounded.Healing, JewelSky, JewelSkySoft, JewelSkyGlow, unitName)
            u.contains("jiwa") || u.contains("saraf") || u.contains("konsel") ->
                JewelIconSpec(Icons.Rounded.Psychology, JewelIndigo, JewelIndigoSoft, JewelIndigoGlow, unitName)
            u.contains("rehab") || u.contains("fisio") ->
                JewelIconSpec(Icons.Rounded.DirectionsRun, JewelAmber, GoldSoft, Gold400, unitName)
            else ->
                JewelIconSpec(Icons.Rounded.MedicalServices, JewelSky, JewelSkySoft, JewelSkyGlow, unitName)
        }
    }

    val kpiIkm = JewelIconSpec(Icons.Rounded.BarChart, JewelIndigo, JewelIndigoSoft, JewelIndigoGlow, "Indeks Kepuasan Masyarakat")
    val kpiKepuasan = JewelIconSpec(Icons.Rounded.SentimentVerySatisfied, Emerald600, EmeraldSoft, Emerald300, "Kepuasan Pasien")
    val kpiTopUnit = JewelIconSpec(Icons.Rounded.EmojiEvents, JewelAmber, GoldSoft, Gold400, "Unit Layanan Favorit")
    val kpiKeramahan = JewelIconSpec(Icons.Rounded.VolunteerActivism, JewelRose, JewelRoseSoft, JewelRoseGlow, "Indeks Keramahan Staf")

    val sectionExplore = JewelIconSpec(Icons.Rounded.Explore, JewelIndigo, JewelIndigoSoft, JewelIndigoGlow, "Eksplorasi Data")
    val sectionDiscovery = JewelIconSpec(Icons.Rounded.Lightbulb, JewelAmber, GoldSoft, Gold400, "Fakta Penasaran")
    val sectionInsight = JewelIconSpec(Icons.Rounded.Insights, Emerald600, EmeraldSoft, Emerald300, "Ringkasan Cerdas")
    val sectionTrend = JewelIconSpec(Icons.Rounded.TrendingUp, JewelTeal, JewelTealSoft, JewelTealGlow, "Tren Mutu")
    val sectionPromo = JewelIconSpec(Icons.Rounded.Campaign, JewelPink, JewelPinkSoft, JewelPinkGlow, "Promosi RSUD")
}

@Composable
fun ColorfulIconBadge(
    spec: JewelIconSpec,
    modifier: Modifier = Modifier,
    boxSize: Dp = 42.dp,
    iconSize: Dp = 22.dp,
    cornerRadius: Dp = 13.dp,
    darkGlassStyle: Boolean = false,
    pulseGlow: Boolean = false
) {
    val scaleFactor = if (pulseGlow) {
        val transition = rememberInfiniteTransition(label = "badge_pulse_${spec.contentDescription}")
        val pulse by transition.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_scale"
        )
        pulse
    } else {
        1f
    }

    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = if (darkGlassStyle) {
        modifier
            .scale(scaleFactor)
            .size(boxSize)
            .shadow(elevation = 10.dp, shape = shape, ambientColor = spec.borderGlow, spotColor = spec.borderGlow)
            .clip(shape)
            .background(spec.containerBg)
            .border(1.5.dp, spec.borderGlow.copy(alpha = 0.88f), shape)
    } else {
        modifier
            .scale(scaleFactor)
            .size(boxSize)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(spec.containerBg, spec.containerBg.copy(alpha = 0.65f))
                )
            )
            .border(1.dp, spec.tint.copy(alpha = 0.25f), shape)
    }

    Box(
        modifier = baseModifier,
        contentAlignment = Alignment.Center
    ) {
        if (!darkGlassStyle) {
            Box(
                modifier = Modifier
                    .size(boxSize * 0.72f)
                    .clip(CircleShape)
                    .background(spec.borderGlow.copy(alpha = 0.14f))
            )
        }
        Icon(
            imageVector = spec.icon,
            contentDescription = spec.contentDescription,
            tint = spec.tint,
            modifier = Modifier.size(iconSize)
        )
    }
}
