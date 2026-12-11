package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PortalConfigStore
import com.example.data.model.PortalConnectionConfig
import com.example.data.model.PresentationTopic
import com.example.data.model.PublicAiAnalysisResult
import com.example.data.model.PublicShowcaseData
import com.example.data.model.TrendPoint
import com.example.data.model.UnsurScore
import com.example.data.repository.SisekarRepository
import com.example.security.CyberSecurityGuard
import com.example.security.SecurityPosture
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class UnsurChartMode { BAR, RADAR }
enum class TrendMode { MONTHLY, WEEKLY }

enum class DashboardSection {
    TOP,
    KPI,
    DISCOVERY,
    EXPLORE,
    VISITOR_ANALYTICS,
    TOP3,
    UNSUR_CHART,
    TREND_CHART,
    UNSUR_BREAKDOWN,
    LEADERBOARD
}

sealed interface DetailModalContent {
    data class KpiDetail(val kpiType: String) : DetailModalContent
    data class UnsurDetail(val unsur: UnsurScore) : DetailModalContent
    data class TrendDetail(val index: Int, val point: TrendPoint, val previous: TrendPoint?, val mode: TrendMode) : DetailModalContent
}

data class SisekarUiState(
    val isLoading: Boolean = true,
    val isRefreshingAnalytics: Boolean = false,
    val showcaseData: PublicShowcaseData = PublicShowcaseData(),
    val selectedUnit: String = "ALL",
    val knownUnits: List<String> = emptyList(),
    val unsurChartMode: UnsurChartMode = UnsurChartMode.BAR,
    val trendMode: TrendMode = TrendMode.MONTHLY,
    val errorBanner: String? = null,
    val activeDetailModal: DetailModalContent? = null,
    val isPresentationOpen: Boolean = false,
    val presentationTopic: PresentationTopic = PresentationTopic.EXECUTIVE,
    val isAnalyzingPresentation: Boolean = false,
    val presentationResult: PublicAiAnalysisResult? = null,
    val config: PortalConnectionConfig = PortalConnectionConfig(),
    val activeDrawerSection: DashboardSection = DashboardSection.TOP,
    val isFlexBoxMenuMode: Boolean = true,
    val securityPosture: SecurityPosture = SecurityPosture(),
    val isSecurityDialogOpen: Boolean = false
)

class SisekarViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SisekarRepository(PortalConfigStore(application))

    private val _uiState = MutableStateFlow(
        SisekarUiState(securityPosture = CyberSecurityGuard.evaluateSecurityPosture(application))
    )
    val uiState: StateFlow<SisekarUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.configFlow.collect { cfg ->
                _uiState.update { it.copy(config = cfg) }
            }
        }
        viewModelScope.launch {
            repository.flexBoxMenuModeFlow.collect { isFlex ->
                _uiState.update { it.copy(isFlexBoxMenuMode = isFlex) }
            }
        }
        loadShowcase("ALL", forceRefresh = false)
    }

    fun loadShowcase(unit: String, forceRefresh: Boolean = false) {
        val safeUnit = CyberSecurityGuard.sanitizeUserInput(unit, 80).ifEmpty { "ALL" }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, selectedUnit = safeUnit, errorBanner = null) }
            val result = repository.getPublicShowcaseData(unitFilter = safeUnit, forceRefresh = forceRefresh)
            result.fold(
                onSuccess = { data ->
                    _uiState.update { state ->
                        val units = if (data.availableUnits.isNotEmpty()) data.availableUnits else state.knownUnits
                        state.copy(
                            isLoading = false,
                            showcaseData = data,
                            knownUnits = units,
                            errorBanner = data.error?.let { CyberSecurityGuard.redactPotentialPii(it) }
                        )
                    }
                },
                onFailure = {
                    val emptyFallback = repository.getEmptyPublicShowcase(safeUnit)
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            showcaseData = if (state.showcaseData.totalResponden > 0) state.showcaseData else emptyFallback,
                            errorBanner = "Koneksi ke server RSUD Aeramo sedang terganggu. Periksa jaringan HTTPS perangkat Anda lalu muat ulang."
                        )
                    }
                }
            )
        }
    }

    fun refreshCurrentView() {
        loadShowcase(_uiState.value.selectedUnit, forceRefresh = true)
    }

    fun refreshVisitorAnalytics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingAnalytics = true) }
            val updatedAnalytics = repository.refreshVisitorAnalytics(_uiState.value.showcaseData)
            _uiState.update { state ->
                state.copy(
                    isRefreshingAnalytics = false,
                    showcaseData = state.showcaseData.copy(visitorAnalytics = updatedAnalytics)
                )
            }
        }
    }

    fun setFlexBoxMenuMode(enabled: Boolean) {
        _uiState.update { it.copy(isFlexBoxMenuMode = enabled) }
        viewModelScope.launch {
            repository.setFlexBoxMenuMode(enabled)
        }
    }

    fun openSecurityCenter() {
        val refreshedPosture = CyberSecurityGuard.evaluateSecurityPosture(getApplication())
        _uiState.update { it.copy(securityPosture = refreshedPosture, isSecurityDialogOpen = true) }
    }

    fun closeSecurityCenter() {
        _uiState.update { it.copy(isSecurityDialogOpen = false) }
    }

    fun selectUnit(unit: String) {
        loadShowcase(unit, forceRefresh = false)
    }

    fun switchUnsurChartMode(mode: UnsurChartMode) {
        _uiState.update { it.copy(unsurChartMode = mode) }
    }

    fun switchTrendMode(mode: TrendMode) {
        _uiState.update { it.copy(trendMode = mode) }
    }

    fun setActiveDrawerSection(section: DashboardSection) {
        _uiState.update { it.copy(activeDrawerSection = section) }
    }

    fun openKpiDetail(type: String) {
        _uiState.update { it.copy(activeDetailModal = DetailModalContent.KpiDetail(type)) }
    }

    fun openUnsurDetail(unsur: UnsurScore) {
        _uiState.update { it.copy(activeDetailModal = DetailModalContent.UnsurDetail(unsur)) }
    }

    fun openUnsurByCode(code: String) {
        val unsur = _uiState.value.showcaseData.unsurScores.find { it.code.equals(code, ignoreCase = true) }
        if (unsur != null) openUnsurDetail(unsur)
    }

    fun openTrendDetail(index: Int) {
        val state = _uiState.value
        val points = if (state.trendMode == TrendMode.MONTHLY) {
            state.showcaseData.trendMonthly
        } else {
            state.showcaseData.trendWeekly
        }
        val pt = points.getOrNull(index) ?: return
        val prev = if (index > 0) points[index - 1] else null
        _uiState.update {
            it.copy(activeDetailModal = DetailModalContent.TrendDetail(index, pt, prev, state.trendMode))
        }
    }

    fun closeDetailModal() {
        _uiState.update { it.copy(activeDetailModal = null) }
    }

    fun openPresentation(topic: PresentationTopic = PresentationTopic.EXECUTIVE) {
        _uiState.update {
            it.copy(
                isPresentationOpen = true,
                presentationTopic = topic
            )
        }
        runPresentationAnalysis(topic, "")
    }

    fun closePresentation() {
        _uiState.update { it.copy(isPresentationOpen = false) }
    }

    fun runPresentationAnalysis(topic: PresentationTopic, customQuestion: String = "") {
        val safeQuestion = CyberSecurityGuard.sanitizeUserInput(customQuestion, maxLength = 220)
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    presentationTopic = topic,
                    isAnalyzingPresentation = true
                )
            }
            val result = repository.analyzePublicAi(
                summary = _uiState.value.showcaseData,
                topic = topic,
                customQuestion = safeQuestion
            )
            _uiState.update {
                it.copy(
                    isAnalyzingPresentation = false,
                    presentationResult = result
                )
            }
        }
    }
}
