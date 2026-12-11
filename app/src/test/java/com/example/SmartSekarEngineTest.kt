package com.example

import com.example.data.model.PresentationTopic
import com.example.data.model.PublicShowcaseData
import com.example.data.model.TopUnit
import com.example.data.model.TrendPoint
import com.example.data.model.UnitHighlight
import com.example.data.model.UnsurScore
import com.example.data.remote.SisekarNetworkClient
import com.example.domain.SmartSekarEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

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
}
