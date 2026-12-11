package com.example.data.repository

import com.example.data.local.PortalConfigStore
import com.example.data.model.PortalConnectionConfig
import com.example.data.model.PortalVisitorAnalytics
import com.example.data.model.PresentationTopic
import com.example.data.model.PublicAiAnalysisResult
import com.example.data.model.PublicShowcaseData
import com.example.data.model.WorkerRequest
import com.example.data.remote.SisekarApiService
import com.example.data.remote.SisekarNetworkClient
import com.example.domain.SmartSekarEngine
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap

class SisekarRepository(
    private val configStore: PortalConfigStore,
    private val apiService: SisekarApiService = SisekarNetworkClient.apiService
) {
    private val showcaseCache = ConcurrentHashMap<String, PublicShowcaseData>()
    private val aiCache = ConcurrentHashMap<String, PublicAiAnalysisResult>()
    @Volatile
    private var visitLoggedThisSession = false

    val configFlow = configStore.configFlow
    val flexBoxMenuModeFlow = configStore.flexBoxMenuModeFlow

    suspend fun setFlexBoxMenuMode(enabled: Boolean) {
        configStore.setFlexBoxMenuMode(enabled)
    }

    suspend fun getPublicShowcaseData(
        unitFilter: String = "ALL",
        forceRefresh: Boolean = false
    ): Result<PublicShowcaseData> {
        val unitKey = unitFilter.trim().ifEmpty { "ALL" }
        val config = configFlow.first()

        if (!forceRefresh) {
            showcaseCache[unitKey]?.let { cached ->
                return Result.success(cached)
            }
        }

        val gasUrl = config.gasWebAppUrl.trim().ifEmpty {
            PortalConnectionConfig.DEFAULT_GAS_WEB_APP_URL
        }

        val localSessions = if (!visitLoggedThisSession) {
            visitLoggedThisSession = true
            configStore.incrementAndroidVisitCount()
        } else {
            configStore.getAndroidVisitCount()
        }

        return try {
            val response = apiService.getPublicShowcase(
                fullUrl = gasUrl,
                unit = unitKey,
                platform = "android",
                source = "android_app",
                channel = "android"
            )
            val dto = response.data
            if (response.success && dto != null) {
                var liveData = dto.toDomain().copy(isPreviewMode = false)
                val envelopeVisitor = (response.visitorAnalytics ?: response.analytics)?.toDomain()
                var visitorAnalytics = if (liveData.visitorAnalytics.isServerSynced) {
                    liveData.visitorAnalytics
                } else {
                    envelopeVisitor ?: liveData.visitorAnalytics
                }

                // Attempt optional dedicated track/fetch endpoints without failing showcase load
                val loggedOnServer = runCatching {
                    val bodyStr = apiService.trackPortalVisit(
                        fullUrl = gasUrl,
                        unit = unitKey
                    ).string()
                    bodyStr.contains("\"success\":true", ignoreCase = true) ||
                        bodyStr.contains("recorded", ignoreCase = true) ||
                        bodyStr.contains("ok", ignoreCase = true)
                }.getOrDefault(false)

                if (!visitorAnalytics.isServerSynced) {
                    val fetchedVisitor = fetchVisitorAnalyticsInternal(gasUrl)
                    if (fetchedVisitor != null) {
                        visitorAnalytics = fetchedVisitor
                    }
                }

                visitorAnalytics = visitorAnalytics.copy(
                    localAndroidSessions = localSessions,
                    androidVisitLoggedOnServer = loggedOnServer || visitorAnalytics.isServerSynced
                )
                liveData = liveData.copy(visitorAnalytics = visitorAnalytics)
                showcaseCache[unitKey] = liveData
                Result.success(liveData)
            } else {
                Result.failure(
                    IllegalStateException(response.message ?: "Server SISEKAR mengembalikan respons tidak valid.")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun refreshVisitorAnalytics(currentData: PublicShowcaseData): PortalVisitorAnalytics {
        val config = configFlow.first()
        val gasUrl = config.gasWebAppUrl.trim().ifEmpty {
            PortalConnectionConfig.DEFAULT_GAS_WEB_APP_URL
        }
        val localSessions = configStore.getAndroidVisitCount().coerceAtLeast(1)

        val loggedOnServer = runCatching {
            val bodyStr = apiService.trackPortalVisit(
                fullUrl = gasUrl,
                unit = currentData.unitFilter
            ).string()
            bodyStr.contains("\"success\":true", ignoreCase = true)
        }.getOrDefault(false)

        val remote = fetchVisitorAnalyticsInternal(gasUrl)
        return if (remote != null) {
            remote.copy(
                localAndroidSessions = localSessions,
                androidVisitLoggedOnServer = true
            )
        } else {
            currentData.visitorAnalytics.copy(
                localAndroidSessions = localSessions,
                androidVisitLoggedOnServer = loggedOnServer || currentData.visitorAnalytics.androidVisitLoggedOnServer
            )
        }
    }

    private suspend fun fetchVisitorAnalyticsInternal(gasUrl: String): PortalVisitorAnalytics? {
        return runCatching {
            val res = apiService.getVisitorAnalytics(fullUrl = gasUrl)
            val dto = res.data ?: res.visitorAnalytics ?: res.analytics
            if (res.success && dto != null) dto.toDomain() else null
        }.getOrNull()
    }

    suspend fun analyzePublicAi(
        summary: PublicShowcaseData,
        topic: PresentationTopic,
        customQuestion: String = ""
    ): PublicAiAnalysisResult {
        val cleanQ = customQuestion.trim().take(220)
        val cacheKey = "${summary.unitFilter}|${topic.apiKey}|$cleanQ|${summary.totalResponden}"
        aiCache[cacheKey]?.let { return it }

        val config = configFlow.first()
        if (config.workerUrl.isNotBlank() &&
            config.publicApiKey.isNotBlank() &&
            summary.totalResponden > 0
        ) {
            try {
                val response = apiService.analyzePublicAiWorker(
                    workerUrl = config.workerUrl.trim(),
                    projectId = config.projectId.trim(),
                    publicKey = config.publicApiKey.trim(),
                    request = WorkerRequest(
                        action = "analyze_public_ai",
                        payload = mapOf(
                            "summary" to summary,
                            "topic" to topic.apiKey,
                            "customQuestion" to cleanQ
                        )
                    )
                )
                if (response.success && response.data != null) {
                    aiCache[cacheKey] = response.data
                    return response.data
                }
            } catch (_: Exception) {
                // Fall back to deterministic Smart Engine SISEKAR cleanly
            }
        }

        val computed = SmartSekarEngine.analyze(summary, topic, cleanQ)
        aiCache[cacheKey] = computed
        return computed
    }

    fun getEmptyPublicShowcase(unitFilter: String): PublicShowcaseData {
        val sdf = SimpleDateFormat("dd MMMM yyyy, HH:mm 'WITA'", Locale("id", "ID")).apply {
            timeZone = TimeZone.getTimeZone("Asia/Makassar")
        }
        return PublicShowcaseData(
            unitFilter = unitFilter,
            totalResponden = 0,
            avgIkm = 0.0,
            mutuGrade = "-",
            mutuLabel = "Memuat Data",
            kepuasanRate = 0.0,
            keramahanRate = 0.0,
            unsurScores = emptyList(),
            unitHighlights = emptyList(),
            availableUnits = emptyList(),
            top3Highlights = emptyList(),
            trendMonthly = emptyList(),
            trendWeekly = emptyList(),
            topUnit = null,
            sekarInsight = "RSUD Aeramo terus berkomitmen menghadirkan pelayanan kesehatan yang transparan, ramah, dan terukur bagi masyarakat Kabupaten Nagekeo.",
            lastUpdated = sdf.format(Date()),
            isPreviewMode = false
        )
    }
}
