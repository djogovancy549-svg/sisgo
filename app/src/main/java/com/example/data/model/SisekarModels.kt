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
    val visitorAnalytics: VisitorAnalyticsDto? = null,
    val analytics: VisitorAnalyticsDto? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class GasVisitorAnalyticsResponse(
    val success: Boolean = false,
    val data: VisitorAnalyticsDto? = null,
    val visitorAnalytics: VisitorAnalyticsDto? = null,
    val analytics: VisitorAnalyticsDto? = null,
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
    val error: String? = null,
    val visitorAnalytics: VisitorAnalyticsDto? = null,
    val visitorStats: VisitorAnalyticsDto? = null,
    val analytics: VisitorAnalyticsDto? = null,
    val visitors: VisitorAnalyticsDto? = null,
    val totalVisitors: Int? = null,
    val todayVisitors: Int? = null,
    val webVisitors: Int? = null,
    val androidVisitors: Int? = null
) {
    fun toDomain(): PublicShowcaseData {
        val rawVisitor = visitorAnalytics ?: visitorStats ?: analytics ?: visitors
        val resolvedVisitors = rawVisitor?.toDomain() ?: if (
            totalVisitors != null || todayVisitors != null || webVisitors != null || androidVisitors != null
        ) {
            val web = webVisitors ?: 0
            val android = androidVisitors ?: 0
            val total = totalVisitors ?: (web + android)
            PortalVisitorAnalytics(
                totalVisits = total,
                todayVisits = todayVisitors ?: 0,
                webVisits = web,
                androidVisits = android,
                isServerSynced = true
            )
        } else {
            PortalVisitorAnalytics()
        }

        return PublicShowcaseData(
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
            error = error,
            visitorAnalytics = resolvedVisitors
        )
    }
}

@JsonClass(generateAdapter = true)
data class VisitorAnalyticsDto(
    val totalVisits: Int? = null,
    val totalVisitors: Int? = null,
    val total: Int? = null,
    val todayVisits: Int? = null,
    val todayVisitors: Int? = null,
    val today: Int? = null,
    val weekVisits: Int? = null,
    val monthVisits: Int? = null,
    val webVisits: Int? = null,
    val webVisitors: Int? = null,
    val web: Int? = null,
    val androidVisits: Int? = null,
    val androidVisitors: Int? = null,
    val android: Int? = null,
    val mobileVisits: Int? = null,
    val lastVisitAt: String? = null,
    val lastUpdated: String? = null,
    val dailyTrend: List<VisitorTrendDto>? = null,
    val daily: List<VisitorTrendDto>? = null,
    val trend: List<VisitorTrendDto>? = null,
    val byPlatform: List<VisitorPlatformDto>? = null,
    val byUnit: List<VisitorPlatformDto>? = null
) {
    fun toDomain(): PortalVisitorAnalytics {
        val platformWeb = byPlatform.orEmpty()
            .firstOrNull { (it.label ?: it.name ?: "").contains("web", ignoreCase = true) }
            ?.let { it.count ?: it.visits ?: 0 }
        val platformAndroid = byPlatform.orEmpty()
            .firstOrNull { (it.label ?: it.name ?: "").contains("android", ignoreCase = true) }
            ?.let { it.count ?: it.visits ?: 0 }

        val resolvedWeb = webVisits ?: webVisitors ?: web ?: platformWeb ?: 0
        val resolvedAndroid = androidVisits ?: androidVisitors ?: android ?: mobileVisits ?: platformAndroid ?: 0
        val resolvedTotal = totalVisits ?: totalVisitors ?: total ?: (resolvedWeb + resolvedAndroid)
        val resolvedToday = todayVisits ?: todayVisitors ?: today ?: 0

        val trendList = (dailyTrend ?: daily ?: trend).orEmpty().map {
            VisitorTrendPoint(
                label = it.label ?: it.date ?: "-",
                total = it.total ?: it.count ?: it.visits ?: ((it.web ?: 0) + (it.android ?: 0)),
                web = it.web ?: 0,
                android = it.android ?: 0
            )
        }
        val unitList = byUnit.orEmpty().map {
            VisitorUnitStat(
                unit = it.name ?: it.label ?: "-",
                visits = it.count ?: it.visits ?: 0
            )
        }.filter { it.unit.isNotBlank() && it.unit != "-" }

        return PortalVisitorAnalytics(
            totalVisits = resolvedTotal,
            todayVisits = resolvedToday,
            weekVisits = weekVisits ?: 0,
            monthVisits = monthVisits ?: 0,
            webVisits = resolvedWeb,
            androidVisits = resolvedAndroid,
            lastUpdated = lastVisitAt ?: lastUpdated ?: "",
            dailyTrend = trendList,
            topVisitedUnits = unitList,
            isServerSynced = true
        )
    }
}

@JsonClass(generateAdapter = true)
data class VisitorTrendDto(
    val label: String? = null,
    val date: String? = null,
    val total: Int? = null,
    val count: Int? = null,
    val visits: Int? = null,
    val web: Int? = null,
    val android: Int? = null
)

@JsonClass(generateAdapter = true)
data class VisitorPlatformDto(
    val label: String? = null,
    val name: String? = null,
    val count: Int? = null,
    val visits: Int? = null
)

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
    val isPreviewMode: Boolean = false,
    val visitorAnalytics: PortalVisitorAnalytics = PortalVisitorAnalytics()
)

data class PortalVisitorAnalytics(
    val totalVisits: Int = 0,
    val todayVisits: Int = 0,
    val weekVisits: Int = 0,
    val monthVisits: Int = 0,
    val webVisits: Int = 0,
    val androidVisits: Int = 0,
    val localAndroidSessions: Int = 0,
    val lastUpdated: String = "",
    val dailyTrend: List<VisitorTrendPoint> = emptyList(),
    val topVisitedUnits: List<VisitorUnitStat> = emptyList(),
    val isServerSynced: Boolean = false,
    val androidVisitLoggedOnServer: Boolean = false
)

data class VisitorTrendPoint(
    val label: String = "",
    val total: Int = 0,
    val web: Int = 0,
    val android: Int = 0
)

data class VisitorUnitStat(
    val unit: String = "",
    val visits: Int = 0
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
        val LEGACY_GAS_WEB_APP_URLS = setOf(
            "https://script.google.com/macros/s/AKfycbwJkdWP7q89QwlZIe7gFwv0b9YmGkd4XgcB00pqy1yesJ-L_KPxTeTJyDLVvItXdvlMzw/exec",
            "https://script.google.com/macros/s/AKfycbxhD0znpidXXHvMGZ5WFfq4Yqj6DieXMJPulwOOlVvltHaU_W8JIVSvAHGmIaMMGdAurw/exec",
            "https://script.google.com/macros/s/AKfycbwnK3g5RcdRH9EUxTxpDV8CLHDZR_i-8ET9Mt0NdHOOWTTYy3f9yF94gXUNZZFGy4sC9A/exec"
        )
        const val DEFAULT_GAS_WEB_APP_URL =
            "https://script.google.com/macros/s/AKfycbyZqrid7BaUDZH8eYZ78AkAXKqQM0d7oksvEeMehUkZO6LajKCHwGxZ4TJFtonhZaieeA/exec"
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
