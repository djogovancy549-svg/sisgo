package com.example

import com.example.data.model.PortalConnectionConfig
import com.example.data.model.PresentationTopic
import com.example.data.model.PublicShowcaseData
import com.example.data.model.TopUnit
import com.example.data.model.TrendPoint
import com.example.data.model.UnitHighlight
import com.example.data.model.UnsurScore
import com.example.data.remote.SisekarNetworkClient
import com.example.domain.SmartSekarEngine
import com.example.security.CyberSecurityGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class SmartSekarEngineTest {

    private val sampleSummary = PublicShowcaseData(
        unitFilter = "ALL",
        totalResponden = 250,
        avgIkm = 89.40,
        mutuGrade = "A",
        mutuLabel = "Sangat Baik",
        kepuasanRate = 94.0,
        keramahanRate = 96.0,
        unsurScores = listOf(
            UnsurScore("U7", "q7", "Perilaku Pelaksana", "Keramahan & Empati Staf", 3.72, 93.0, 96.0),
            UnsurScore("U8", "q8", "Sarana dan Prasarana", "Kenyamanan Fasilitas Ruang", 3.40, 85.0, 87.0)
        ),
        unitHighlights = listOf(
            UnitHighlight("Poli Anak", 120, 92.10, "A", 97.0),
            UnitHighlight("Farmasi", 130, 86.50, "B", 90.0)
        ),
        trendMonthly = listOf(
            TrendPoint("Nov", 88.10, 120),
            TrendPoint("Des", 89.40, 130)
        ),
        topUnit = TopUnit("Poli Anak", 92.10, 120)
    )

    @Test
    fun normalizeDriveImageUrl_extractsDriveFileId() {
        val raw = "https://drive.google.com/file/d/150MyTqbMGNWB8oNbs8zfS9R9oTDpDv91/view?usp=sharing"
        val normalized = SisekarNetworkClient.normalizeDriveImageUrl(raw)
        assertEquals(
            "https://drive.google.com/thumbnail?id=150MyTqbMGNWB8oNbs8zfS9R9oTDpDv91&sz=w1200",
            normalized
        )
    }

    @Test
    fun analyzeExecutive_returnsAccurateMetricsAndStrengths() {
        val result = SmartSekarEngine.analyze(sampleSummary, PresentationTopic.EXECUTIVE)
        assertTrue(result.headline.contains("89,40") || result.headline.contains("89.40"))
        assertTrue(result.strengths.isNotEmpty())
        assertEquals("A", result.metricsSnapshot?.mutuGrade)
    }

    @Test
    fun analyzeCustomQuestion_matchesSpecificUnsur() {
        val result = SmartSekarEngine.analyze(sampleSummary, PresentationTopic.CUSTOM, "Bagaimana kondisi fasilitas u8?")
        assertTrue(result.headline.contains("U8"))
        assertTrue(result.narrative.contains("Sarana dan Prasarana"))
    }

    @Test
    fun cyberSecurityGuard_allowsOfficialEndpointsOnly() {
        assertTrue(CyberSecurityGuard.isAllowedApiEndpoint(PortalConnectionConfig.DEFAULT_GAS_WEB_APP_URL))
        assertTrue(CyberSecurityGuard.isAllowedApiEndpoint(PortalConnectionConfig.DEFAULT_WORKER_URL))
        assertTrue(CyberSecurityGuard.isAllowedApiEndpoint("https://script.googleusercontent.com/macros/echo?user_content_key=abc"))

        assertFalse(CyberSecurityGuard.isAllowedApiEndpoint("http://script.google.com/macros/s/abc/exec"))
        assertFalse(CyberSecurityGuard.isAllowedApiEndpoint("https://127.0.0.1/admin"))
        assertFalse(CyberSecurityGuard.isAllowedApiEndpoint("https://localhost:8443/api"))
        assertFalse(CyberSecurityGuard.isAllowedApiEndpoint("https://evil.example.com/steal"))
        assertFalse(CyberSecurityGuard.isAllowedApiEndpoint("https://user:pass@script.google.com/macros"))
    }

    @Test
    fun cyberSecurityGuard_sanitizesInputAndRedactsPii() {
        val dirty = "<script>alert(1)</script>  javascript:test   Halo   IGD \u0007 "
        val cleaned = CyberSecurityGuard.sanitizeUserInput(dirty, 80)
        assertFalse(cleaned.contains("<script>"))
        assertFalse(cleaned.contains("javascript:"))
        assertTrue(cleaned.contains("Halo IGD"))

        val piiText = "Hubungi 081234567890 atau pasien@example.com NIK 5316010101900001"
        val redacted = CyberSecurityGuard.redactPotentialPii(piiText)
        assertFalse(redacted.contains("081234567890"))
        assertFalse(redacted.contains("pasien@example.com"))
        assertFalse(redacted.contains("5316010101900001"))
    }

    @Test
    fun cyberSecurityGuard_confinesReportFileInsideReportsDirectory() {
        val tempRoot = Files.createTempDirectory("sisekar_sec_test").toFile()
        try {
            val safeFile = CyberSecurityGuard.resolveConfinedReportFile(tempRoot, "../../outside.pdf")
            assertTrue(safeFile.canonicalPath.contains("${java.io.File.separator}reports${java.io.File.separator}"))
        } finally {
            tempRoot.deleteRecursively()
        }
    }
}
