package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
import com.example.ui.theme.Emerald300

data class JewelIconSpec(
    val icon: ImageVector,
    val tint: Color,
    val containerBg: Color,
    val borderGlow: Color,
    val contentDescription: String
)

object SisekarJewelIcons {

    val orbitIcons: List<JewelIconSpec> = listOf(
        JewelIconSpec(Icons.Rounded.MedicalServices, JewelSkyGlow, Color(0x880C2242), JewelSkyGlow, "Layanan Medis"),
        JewelIconSpec(Icons.Rounded.Favorite, JewelRoseGlow, Color(0x882D0E26), JewelRoseGlow, "Kepedulian Pasien"),
        JewelIconSpec(Icons.Rounded.Star, Gold400, Color(0x882E2208), Gold400, "Mutu Unggul"),
        JewelIconSpec(Icons.Rounded.LocalHospital, Emerald300, Color(0x88072B23), Emerald300, "RSUD Aeramo"),
        JewelIconSpec(Icons.Rounded.BarChart, JewelVioletGlow, Color(0x881F153E), JewelVioletGlow, "Statistik IKM"),
        JewelIconSpec(Icons.Rounded.HealthAndSafety, JewelPinkGlow, Color(0x882C0F29), JewelPinkGlow, "Keselamatan Pasien"),
        JewelIconSpec(Icons.Rounded.Shield, JewelOrangeGlow, Color(0x882E180B), JewelOrangeGlow, "Zero PII"),
        JewelIconSpec(Icons.Rounded.AutoAwesome, JewelTealGlow, Color(0x88092938), JewelTealGlow, "Inovasi Digital")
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

    val kpiIkm = JewelIconSpec(Icons.Rounded.BarChart, JewelIndigo, JewelIndigoSoft, JewelIndigoGlow, "Indeks Kepuasan Masyarakat")
    val kpiKepuasan = JewelIconSpec(Icons.Rounded.SentimentVerySatisfied, Emerald600, EmeraldSoft, Emerald300, "Kepuasan Pasien")
    val kpiTopUnit = JewelIconSpec(Icons.Rounded.EmojiEvents, JewelAmber, GoldSoft, Gold400, "Unit Layanan Favorit")
    val kpiKeramahan = JewelIconSpec(Icons.Rounded.VolunteerActivism, JewelRose, JewelRoseSoft, JewelRoseGlow, "Indeks Keramahan Staf")
}

@Composable
fun ColorfulIconBadge(
    spec: JewelIconSpec,
    modifier: Modifier = Modifier,
    boxSize: Dp = 42.dp,
    iconSize: Dp = 22.dp,
    cornerRadius: Dp = 13.dp,
    darkGlassStyle: Boolean = false
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = if (darkGlassStyle) {
        modifier
            .size(boxSize)
            .shadow(elevation = 8.dp, shape = shape, ambientColor = spec.borderGlow, spotColor = spec.borderGlow)
            .clip(shape)
            .background(spec.containerBg)
            .border(1.5.dp, spec.borderGlow.copy(alpha = 0.85f), shape)
    } else {
        modifier
            .size(boxSize)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(spec.containerBg, spec.containerBg.copy(alpha = 0.65f))
                )
            )
            .border(1.dp, spec.tint.copy(alpha = 0.22f), shape)
    }

    Box(
        modifier = baseModifier,
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = spec.icon,
            contentDescription = spec.contentDescription,
            tint = spec.tint,
            modifier = Modifier.size(iconSize)
        )
    }
}
