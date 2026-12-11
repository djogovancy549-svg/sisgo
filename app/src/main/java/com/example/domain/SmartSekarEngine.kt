package com.example.domain

import com.example.data.model.MetricsSnapshot
import com.example.data.model.PresentationTopic
import com.example.data.model.PublicAiAnalysisResult
import com.example.data.model.PublicShowcaseData
import com.example.security.CyberSecurityGuard
import java.util.Locale
import kotlin.math.max

/**
 * Smart Engine SISEKAR (Tanpa API AI eksternal):
 * Menyusun ringkasan eksekutif, strategi peningkatan mutu ke grade A,
 * evaluasi unit layanan, promosi RSUD Aeramo, serta jawaban atas pertanyaan khusus pimpinan/publik
 * langsung dari data agregat terverifikasi (Zero PII).
 */
object SmartSekarEngine {

    fun analyze(
        summary: PublicShowcaseData,
        topic: PresentationTopic,
        customQuestion: String = ""
    ): PublicAiAnalysisResult {
        val sanitizedQuestion = CyberSecurityGuard.redactPotentialPii(
            CyberSecurityGuard.sanitizeUserInput(customQuestion, maxLength = 220)
        )
        val scope = if (summary.unitFilter == "ALL") "Seluruh Unit Layanan RSUD Aeramo" else summary.unitFilter
        val sortedUnsurs = summary.unsurScores.sortedByDescending { it.ikmScore }
        val strongest = sortedUnsurs.firstOrNull()
        val weakest = sortedUnsurs.lastOrNull()
        val gapToA = max(0.0, 88.31 - summary.avgIkm)
        val trendPoints = summary.trendMonthly
        val trendDelta = if (trendPoints.size >= 2) {
            trendPoints.last().avgIkm - trendPoints[trendPoints.size - 2].avgIkm
        } else 0.0

        val snapshot = MetricsSnapshot(
            ikm = summary.avgIkm,
            mutuGrade = summary.mutuGrade,
            mutuLabel = summary.mutuLabel,
            kepuasanRate = summary.kepuasanRate,
            keramahanRate = summary.keramahanRate,
            responden = summary.totalResponden,
            gapToA = formatTwoDecimals(gapToA),
            trendDelta = formatTwoDecimals(trendDelta),
            topUnitName = summary.topUnit?.unit ?: "-",
            topUnitIkm = summary.topUnit?.avgIkm ?: 0.0
        )

        if (summary.totalResponden == 0) {
            return PublicAiAnalysisResult(
                mode = "Smart Engine SISEKAR",
                headline = "Menunggu Sinkronisasi Data Survei",
                narrative = "Belum terdapat data responden terverifikasi pada cakupan $scope. Hubungkan URL Web App Google Apps Script pada menu Pengaturan Koneksi atau aktifkan Mode Pratinjau untuk melihat simulasi paparan.",
                strengths = listOf(
                    "Sistem menerapkan standar Zero PII sesuai PermenPAN-RB No. 14 Tahun 2017.",
                    "Siap menyajikan 9 unsur pelayanan publik secara real-time."
                ),
                recommendations = listOf(
                    "Lengkapi URL Web App Apps Script (/exec) pada ikon Pengaturan Koneksi di pojok kanan atas.",
                    "Lakukan uji ping untuk memastikan konektivitas ke Spreadsheet Data_Survei_Aeramo."
                ),
                metricsSnapshot = snapshot
            )
        }

        val cleanQ = sanitizedQuestion.trim().lowercase(Locale.ROOT)
        if (topic == PresentationTopic.CUSTOM && cleanQ.isNotEmpty()) {
            return buildCustomAnswer(cleanQ, summary, scope, sortedUnsurs, snapshot, gapToA, trendDelta)
        }

        return when (topic) {
            PresentationTopic.PROMO -> {
                PublicAiAnalysisResult(
                    mode = "Promosi Publik RSUD Aeramo",
                    headline = "RSUD Aeramo: Kebanggaan Masyarakat Kabupaten Nagekeo",
                    narrative = "Berdasarkan ${summary.totalResponden} suara pasien terverifikasi pada $scope, tingkat kepuasan masyarakat mencapai ${formatPct(summary.kepuasanRate)}% dan keramahan staf ${formatPct(summary.keramahanRate)}% dengan predikat Mutu ${summary.mutuGrade} (${summary.mutuLabel}).",
                    strengths = buildList {
                        add("${formatPct(summary.kepuasanRate)}% pasien menyatakan Puas dan Sangat Puas atas layanan RSUD Aeramo.")
                        add("Keramahan, kesopanan, dan empati tenaga medis diapresiasi oleh ${formatPct(summary.keramahanRate)}% responden.")
                        strongest?.let {
                            add("Keunggulan tertinggi diraih unsur ${it.code} (${it.publicLabel}) dengan skor ${formatTwo(it.avgScore)} / 4.00.")
                        }
                    },
                    recommendations = listOf(
                        "Komitmen penuh transparansi kinerja publik tanpa batas untuk masyarakat Nagekeo.",
                        "Akselerasi layanan kesehatan modern berbasis budaya lokal dan ramah keluarga.",
                        "Terus tingkatkan kenyamanan fasilitas guna mempertahankan kepercayaan masyarakat."
                    ),
                    metricsSnapshot = snapshot
                )
            }

            PresentationTopic.IMPROVEMENT -> {
                val focusText = weakest?.let {
                    "Prioritas utama perbaikan berada pada ${it.code} (${it.publicLabel}) dengan nilai IKM ${formatTwo(it.ikmScore)}."
                } ?: "Seluruh indikator berada dalam pemantauan berkala."
                val gapMessage = if (gapToA > 0) {
                    "Dibutuhkan kenaikan +${formatTwo(gapToA)} poin IKM untuk menembus ambang batas Mutu A (88,31)."
                } else {
                    "RSUD Aeramo telah melampaui ambang batas Mutu A (88,31)! Fokus beralih ke konsistensi standar layanan."
                }
                PublicAiAnalysisResult(
                    mode = "Strategi Akselerasi Mutu A",
                    headline = if (gapToA > 0) "Peta Jalan Menuju Mutu A (88,31)" else "Pertahankan Predikat Mutu A (Sangat Baik)",
                    narrative = "$gapMessage $focusText",
                    strengths = sortedUnsurs.take(3).map {
                        "${it.code} • ${it.publicLabel}: IKM ${formatTwo(it.ikmScore)} (${formatPct(it.satisfiedPct)}% puas)"
                    },
                    recommendations = buildList {
                        weakest?.let {
                            add("Lakukan audit lapangan dan percepatan SOP pada unsur ${it.code} (${it.publicLabel}).")
                        }
                        add("Replika standar operasional unit terbaik (${summary.topUnit?.unit ?: "Unggulan"}) ke seluruh unit layanan.")
                        add("Pantau tren mingguan secara berkala oleh jajaran Direksi dan Kepala Ruang.")
                    },
                    metricsSnapshot = snapshot
                )
            }

            PresentationTopic.UNITS -> {
                val topUnits = summary.unitHighlights.take(3)
                val bottomUnit = summary.unitHighlights.lastOrNull()
                PublicAiAnalysisResult(
                    mode = "Evaluasi Kinerja Unit",
                    headline = "Pemeringkatan & Apresiasi Unit Layanan RSUD Aeramo",
                    narrative = "Dari ${summary.unitHighlights.size} unit layanan yang terukur, ${summary.topUnit?.unit ?: "-"} memimpin dengan IKM ${formatTwo(summary.topUnit?.avgIkm ?: 0.0)} (${summary.topUnit?.responden ?: 0} responden).",
                    strengths = topUnits.mapIndexed { index, unit ->
                        "Peringkat #${index + 1}: ${unit.unit} — IKM ${formatTwo(unit.avgIkm)} (Mutu ${unit.mutuGrade}, ${unit.responden} responden)"
                    },
                    recommendations = buildList {
                        add("Berikan apresiasi pimpinan daerah kepada ${summary.topUnit?.unit ?: "unit terbaik"} sebagai role model layanan.")
                        if (bottomUnit != null && summary.unitHighlights.size > 1) {
                            add("Lakukan pendampingan intensif pada ${bottomUnit.unit} (IKM ${formatTwo(bottomUnit.avgIkm)}) untuk pemerataan mutu.")
                        }
                        add("Gunakan filter per-unit di bilah atas untuk meninjau radar 9 unsur tiap ruangan.")
                    },
                    metricsSnapshot = snapshot
                )
            }

            else -> {
                val deltaPhrase = when {
                    trendDelta > 0 -> "Tren bulanan menunjukkan kenaikan positif +${formatTwo(trendDelta)} poin IKM."
                    trendDelta < 0 -> "Tren bulanan mengalami koreksi ${formatTwo(trendDelta)} poin dan perlu atensi."
                    else -> "Tren kinerja bulanan terpantau stabil."
                }
                PublicAiAnalysisResult(
                    mode = "Smart Engine SISEKAR",
                    headline = "Skor IKM $scope: ${formatTwo(summary.avgIkm)} (Mutu ${summary.mutuGrade})",
                    narrative = "Dari ${summary.totalResponden} responden terverifikasi, RSUD Aeramo meraih IKM ${formatTwo(summary.avgIkm)} (${summary.mutuLabel}). $deltaPhrase",
                    strengths = buildList {
                        strongest?.let {
                            add("Aspek terkuat: ${it.code} ${it.publicLabel} dengan skor ${formatTwo(it.avgScore)}/4.00 (${formatPct(it.satisfiedPct)}% puas).")
                        }
                        add("Kepuasan pasien mencapai ${formatPct(summary.kepuasanRate)}% dan keramahan staf ${formatPct(summary.keramahanRate)}%.")
                        summary.topUnit?.let {
                            add("Unit favorit masyarakat: ${it.unit} dengan IKM ${formatTwo(it.avgIkm)}.")
                        }
                    },
                    recommendations = buildList {
                        weakest?.let {
                            add("Perkuat ${it.code} (${it.publicLabel}, IKM ${formatTwo(it.ikmScore)}) sebagai pengungkit skor tertinggi.")
                        }
                        if (gapToA > 0) {
                            add("Selisih ${formatTwo(gapToA)} poin menuju Mutu A dapat dicapai melalui konsistensi kecepatan layanan.")
                        } else {
                            add("Pertahankan standar Mutu A dan bagikan laporan eksekutif ke Pimpinan Daerah.")
                        }
                    },
                    metricsSnapshot = snapshot
                )
            }
        }
    }

    private fun buildCustomAnswer(
        q: String,
        summary: PublicShowcaseData,
        scope: String,
        sortedUnsurs: List<com.example.data.model.UnsurScore>,
        snapshot: MetricsSnapshot,
        gapToA: Double,
        trendDelta: Double
    ): PublicAiAnalysisResult {
        val matchedUnsur = when {
            q.contains("biaya") || q.contains("tarif") || q.contains("u4") -> summary.unsurScores.find { it.code == "U4" }
            q.contains("kompeten") || q.contains("dokter") || q.contains("nakes") || q.contains("u5") -> summary.unsurScores.find { it.code == "U5" }
            q.contains("informasi") || q.contains("penjelasan") || q.contains("u6") -> summary.unsurScores.find { it.code == "U6" }
            q.contains("fasilitas") || q.contains("sarana") || q.contains("u8") -> summary.unsurScores.find { it.code == "U8" }
            q.contains("ramah") || q.contains("sikap") || q.contains("perilaku") || q.contains("u7") -> summary.unsurScores.find { it.code == "U7" }
            q.contains("waktu") || q.contains("cepat") || q.contains("antre") || q.contains("u3") -> summary.unsurScores.find { it.code == "U3" }
            q.contains("syarat") || q.contains("u1") -> summary.unsurScores.find { it.code == "U1" }
            q.contains("prosedur") || q.contains("alur") || q.contains("u2") -> summary.unsurScores.find { it.code == "U2" }
            q.contains("aduan") || q.contains("keluhan") || q.contains("u9") -> summary.unsurScores.find { it.code == "U9" }
            else -> null
        }

        if (matchedUnsur != null) {
            return PublicAiAnalysisResult(
                mode = "Analisis Indikator ${matchedUnsur.code}",
                headline = "${matchedUnsur.code} • ${matchedUnsur.publicLabel} (${scope})",
                narrative = "Berdasarkan ${summary.totalResponden} responden, unsur ${matchedUnsur.label} meraih nilai IKM ${formatTwo(matchedUnsur.ikmScore)} (skor rata-rata ${formatTwo(matchedUnsur.avgScore)} / 4.00) dengan ${formatPct(matchedUnsur.satisfiedPct)}% pasien menyatakan puas.",
                strengths = listOf(
                    "Indikator resmi PermenPAN-RB: ${matchedUnsur.label}.",
                    "Selisih terhadap rata-rata IKM ($scope): ${if (matchedUnsur.ikmScore >= summary.avgIkm) "+" else ""}${formatTwo(matchedUnsur.ikmScore - summary.avgIkm)} poin."
                ),
                recommendations = listOf(
                    if (matchedUnsur.ikmScore >= 88.31) "Unsur ini sudah berada pada kategori Mutu A (Sangat Baik) dan layak menjadi standar baku."
                    else "Tingkatkan konsistensi di unsur ${matchedUnsur.code} sebesar +${formatTwo(88.31 - matchedUnsur.ikmScore)} poin untuk mencapai Mutu A."
                ),
                metricsSnapshot = snapshot
            )
        }

        if (q.contains("unit") || q.contains("poli") || q.contains("ruang") || q.contains("terbaik")) {
            return analyze(summary, PresentationTopic.UNITS)
        }
        if (q.contains("promosi") || q.contains("nagekeo") || q.contains("bangga")) {
            return analyze(summary, PresentationTopic.PROMO)
        }
        if (q.contains("mutu a") || q.contains("target") || q.contains("perbaik") || q.contains("tingkat")) {
            return analyze(summary, PresentationTopic.IMPROVEMENT)
        }

        val strongest = sortedUnsurs.firstOrNull()
        val weakest = sortedUnsurs.lastOrNull()
        return PublicAiAnalysisResult(
            mode = "Smart Engine SISEKAR",
            headline = "Jawaban Ringkas Kinerja RSUD Aeramo",
            narrative = "Pada cakupan $scope (${summary.totalResponden} responden), skor IKM tercatat ${formatTwo(summary.avgIkm)} dengan Mutu ${summary.mutuGrade} (${summary.mutuLabel}). Kepuasan pasien ${formatPct(summary.kepuasanRate)}% dan tren bulanan ${if (trendDelta >= 0) "+" else ""}${formatTwo(trendDelta)} poin.",
            strengths = listOfNotNull(
                strongest?.let { "Keunggulan tertinggi: ${it.code} (${it.publicLabel}) — IKM ${formatTwo(it.ikmScore)}." },
                summary.topUnit?.let { "Unit terbaik: ${it.unit} (IKM ${formatTwo(it.avgIkm)})." }
            ),
            recommendations = listOfNotNull(
                weakest?.let { "Area penguatan utama: ${it.code} (${it.publicLabel}) dengan IKM ${formatTwo(it.ikmScore)}." },
                if (gapToA > 0) "Target Mutu A (88,31) terpaut ${formatTwo(gapToA)} poin lagi." else "Target Mutu A telah tercapai!"
            ),
            metricsSnapshot = snapshot
        )
    }

    private fun formatTwo(value: Double): String = String.format(Locale("id", "ID"), "%.2f", value)
    private fun formatPct(value: Double): String = String.format(Locale("id", "ID"), "%.0f", value)
    private fun formatTwoDecimals(value: Double): Double = kotlin.math.round(value * 100.0) / 100.0
}
