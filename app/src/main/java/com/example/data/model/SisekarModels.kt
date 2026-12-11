package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GasPingResponse(
    val success: Boolean = false,
    val service: String? = null,
    val timestamp: String? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class GasShowcaseResponse(
    val success: Boolean = false,
    val data: PublicShowcaseDto? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class PublicShowcaseDto(
    val unitFilter: String? = null,
    val totalResponden: Int? = null,
    val avgIkm: Double? = null,
    val mutuGrade: String? = null,
    val mutuLabel: String? = null,
    val kepuasanRate: Double? = null,
    val keramahanRate: Double? = null,
    val unsurScores: List<UnsurScoreDto>? = null,
    val unitHighlights: List<UnitHighlightDto>? = null,
    val availableUnits: List<String>? = null,
    val top3Highlights: List<TopHighlightDto>? = null,
    val trendMonthly: List<TrendPointDto>? = null,
    val trendWeekly: List<TrendPointDto>? = null,
    val topUnit: TopUnitDto? = null,
    val sekarInsight: String? = null,
    val lastUpdated: String? = null,
    val error: String? = null
) {
    fun toDomain(): PublicShowcaseData = PublicShowcaseData(
        unitFilter = unitFilter?.takeIf { it.isNotBlank() } ?: "ALL",
        totalResponden = totalResponden ?: 0,
        avgIkm = avgIkm ?: 0.0,
        mutuGrade = mutuGrade?.takeIf { it.isNotBlank() } ?: "-",
        mutuLabel = mutuLabel?.takeIf { it.isNotBlank() } ?: "Belum Ada Data",
        kepuasanRate = kepuasanRate ?: 0.0,
        keramahanRate = keramahanRate ?: 0.0,
        unsurScores = unsurScores.orEmpty().map { it.toDomain() },
        unitHighlights = unitHighlights.orEmpty().map { it.toDomain() },
        availableUnits = availableUnits.orEmpty().filter { it.isNotBlank() },
        top3Highlights = top3Highlights.orEmpty().map { it.toDomain() },
        trendMonthly = trendMonthly.orEmpty().map { it.toDomain() },
        trendWeekly = trendWeekly.orEmpty().map { it.toDomain() },
        topUnit = topUnit?.takeIf { !it.unit.isNullOrBlank() }?.toDomain(),
        sekarInsight = sekarInsight?.takeIf { it.isNotBlank() }
            ?: "RSUD Aeramo terus berkomitmen menghadirkan pelayanan kesehatan yang transparan, ramah, dan terukur bagi masyarakat Kabupaten Nagekeo.",
        lastUpdated = lastUpdated?.takeIf { it.isNotBlank() } ?: "-",
        error = error
    )
}

@JsonClass(generateAdapter = true)
data class UnsurScoreDto(
    val code: String? = null,
    val key: String? = null,
    val label: String? = null,
    val publicLabel: String? = null,
    val avgScore: Double? = null,
    val ikmScore: Double? = null,
    val satisfiedPct: Double? = null
) {
    fun toDomain() = UnsurScore(
        code = code.orEmpty(),
        key = key.orEmpty(),
        label = label.orEmpty(),
        publicLabel = publicLabel?.takeIf { it.isNotBlank() } ?: label.orEmpty(),
        avgScore = avgScore ?: 0.0,
        ikmScore = ikmScore ?: 0.0,
        satisfiedPct = satisfiedPct ?: 0.0
    )
}

@JsonClass(generateAdapter = true)
data class UnitHighlightDto(
    val unit: String? = null,
    val responden: Int? = null,
    val avgIkm: Double? = null,
    val mutuGrade: String? = null,
    val kepuasanRate: Double? = null
) {
    fun toDomain() = UnitHighlight(
        unit = unit.orEmpty(),
        responden = responden ?: 0,
        avgIkm = avgIkm ?: 0.0,
        mutuGrade = mutuGrade ?: "-",
        kepuasanRate = kepuasanRate ?: 0.0
    )
}

@JsonClass(generateAdapter = true)
data class TopHighlightDto(
    val code: String? = null,
    val publicLabel: String? = null,
    val avgScore: Double? = null,
    val satisfiedPct: Double? = null
) {
    fun toDomain() = TopHighlight(
        code = code.orEmpty(),
        publicLabel = publicLabel.orEmpty(),
        avgScore = avgScore ?: 0.0,
        satisfiedPct = satisfiedPct ?: 0.0
    )
}

@JsonClass(generateAdapter = true)
data class TrendPointDto(
    val label: String? = null,
    val avgIkm: Double? = null,
    val responden: Int? = null
) {
    fun toDomain() = TrendPoint(
        label = label.orEmpty(),
        avgIkm = avgIkm ?: 0.0,
        responden = responden ?: 0
    )
}

@JsonClass(generateAdapter = true)
data class TopUnitDto(
    val unit: String? = null,
    val avgIkm: Double? = null,
    val responden: Int? = null
) {
    fun toDomain() = TopUnit(
        unit = unit.orEmpty(),
        avgIkm = avgIkm ?: 0.0,
        responden = responden ?: 0
    )
}

@JsonClass(generateAdapter = true)
data class WorkerRequest(
    val action: String,
    val payload: Map<String, @JvmSuppressWildcards Any> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class WorkerAiResponse(
    val success: Boolean = false,
    val data: PublicAiAnalysisResult? = null,
    val message: String? = null
)

data class PublicShowcaseData(
    val unitFilter: String = "ALL",
    val totalResponden: Int = 0,
    val avgIkm: Double = 0.0,
    val mutuGrade: String = "-",
    val mutuLabel: String = "Belum Ada Data",
    val kepuasanRate: Double = 0.0,
    val keramahanRate: Double = 0.0,
    val unsurScores: List<UnsurScore> = emptyList(),
    val unitHighlights: List<UnitHighlight> = emptyList(),
    val availableUnits: List<String> = emptyList(),
    val top3Highlights: List<TopHighlight> = emptyList(),
    val trendMonthly: List<TrendPoint> = emptyList(),
    val trendWeekly: List<TrendPoint> = emptyList(),
    val topUnit: TopUnit? = null,
    val sekarInsight: String = "RSUD Aeramo terus berkomitmen menghadirkan pelayanan kesehatan yang transparan, ramah, dan terukur bagi masyarakat Kabupaten Nagekeo.",
    val lastUpdated: String = "-",
    val error: String? = null,
    val isPreviewMode: Boolean = false
)

data class UnsurScore(
    val code: String = "",
    val key: String = "",
    val label: String = "",
    val publicLabel: String = "",
    val avgScore: Double = 0.0,
    val ikmScore: Double = 0.0,
    val satisfiedPct: Double = 0.0
)

data class UnitHighlight(
    val unit: String = "",
    val responden: Int = 0,
    val avgIkm: Double = 0.0,
    val mutuGrade: String = "-",
    val kepuasanRate: Double = 0.0
)

data class TopHighlight(
    val code: String = "",
    val publicLabel: String = "",
    val avgScore: Double = 0.0,
    val satisfiedPct: Double = 0.0
)

data class TrendPoint(
    val label: String = "",
    val avgIkm: Double = 0.0,
    val responden: Int = 0
)

data class TopUnit(
    val unit: String = "",
    val avgIkm: Double = 0.0,
    val responden: Int = 0
)

@JsonClass(generateAdapter = true)
data class PublicAiAnalysisResult(
    val mode: String = "Smart Engine SISEKAR",
    val headline: String = "",
    val narrative: String = "",
    val strengths: List<String> = emptyList(),
    val recommendations: List<String> = emptyList(),
    val metricsSnapshot: MetricsSnapshot? = null
)

@JsonClass(generateAdapter = true)
data class MetricsSnapshot(
    val ikm: Double = 0.0,
    val mutuGrade: String = "-",
    val mutuLabel: String = "-",
    val kepuasanRate: Double = 0.0,
    val keramahanRate: Double = 0.0,
    val responden: Int = 0,
    val gapToA: Double = 0.0,
    val trendDelta: Double = 0.0,
    val topUnitName: String = "-",
    val topUnitIkm: Double = 0.0
)

data class PortalConnectionConfig(
    val gasWebAppUrl: String = DEFAULT_GAS_WEB_APP_URL,
    val workerUrl: String = DEFAULT_WORKER_URL,
    val projectId: String = DEFAULT_PROJECT_ID,
    val publicApiKey: String = "",
    val welcomeImageUrl: String = "",
    val heroImageUrl: String = "",
    val isPreviewMode: Boolean = false
) {
    companion object {
        const val DEFAULT_GAS_WEB_APP_URL =
            "https://script.google.com/macros/s/AKfycbwJkdWP7q89QwlZIe7gFwv0b9YmGkd4XgcB00pqy1yesJ-L_KPxTeTJyDLVvItXdvlMzw/exec"
        const val DEFAULT_WORKER_URL = "https://public-sisekar.cvebi.workers.dev"
        const val DEFAULT_PROJECT_ID = "RSUD_AERAMO_SISEKAR"
        const val RSUD_LOGO_URL = "https://drive.google.com/thumbnail?id=150MyTqbMGNWB8oNbs8zfS9R9oTDpDv91"
    }
}

enum class PresentationTopic(val apiKey: String, val label: String) {
    EXECUTIVE("executive", "Ringkasan Pimpinan"),
    PROMO("promo", "Promosi Nagekeo"),
    IMPROVEMENT("improvement", "Strategi Mutu A"),
    UNITS("units", "Evaluasi Unit"),
    CUSTOM("custom", "Tanya Khusus")
}
