package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.model.PublicShowcaseData
import com.example.security.CyberSecurityGuard
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExecutivePdfExporter {

    private fun safePdfText(raw: String?, maxLen: Int = 400): String {
        val cleaned = CyberSecurityGuard.sanitizeUserInput(raw, maxLen)
        return CyberSecurityGuard.redactPotentialPii(cleaned)
    }

    fun buildPdfFile(context: Context, data: PublicShowcaseData): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 72dpi
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val navy = Color.rgb(11, 31, 58)
        val emerald = Color.rgb(5, 150, 105)
        val gold = Color.rgb(212, 175, 55)
        val slate = Color.rgb(71, 85, 105)
        val border = Color.rgb(203, 213, 225)

        val titlePaint = Paint().apply {
            color = navy
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = slate
            textSize = 10f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = navy
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 10f
            isAntiAlias = true
        }
        val boldBodyPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        var y = 44f
        // Official Letterhead
        canvas.drawText("PEMERINTAH KABUPATEN NAGEKEO", 40f, y, subtitlePaint)
        y += 18f
        canvas.drawText("RUMAH SAKIT UMUM DAERAH AERAMO", 40f, y, titlePaint)
        y += 14f
        canvas.drawText("Ringkasan Eksekutif Indeks Kepuasan Masyarakat (PermenPAN-RB No. 14 Tahun 2017)", 40f, y, subtitlePaint)
        y += 10f

        val linePaint = Paint().apply {
            color = navy
            strokeWidth = 2f
        }
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 18f

        val scope = if (data.unitFilter == "ALL") "Semua Unit Layanan" else safePdfText(data.unitFilter, 60)
        val printDate = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
        canvas.drawText("Cakupan: $scope   |   Dicetak: $printDate", 40f, y, subtitlePaint)
        y += 22f

        // Hero Banner Box
        val heroBoxPaint = Paint().apply { color = navy }
        canvas.drawRoundRect(40f, y, 555f, y + 72f, 10f, 10f, heroBoxPaint)

        val whiteTitle = Paint(titlePaint).apply { color = Color.WHITE; textSize = 22f }
        val goldText = Paint(boldBodyPaint).apply { color = gold; textSize = 10f }
        val whiteSub = Paint(bodyPaint).apply { color = Color.rgb(226, 232, 240); textSize = 10f }

        val ikmStr = if (data.totalResponden > 0) String.format(Locale("id", "ID"), "%.2f", data.avgIkm) else "--"
        canvas.drawText("SKOR IKM TERVERIFIKASI ($scope)", 56f, y + 20f, goldText)
        canvas.drawText("$ikmStr / 100  •  MUTU ${safePdfText(data.mutuGrade, 6)} (${safePdfText(data.mutuLabel, 30)})", 56f, y + 44f, whiteTitle)
        canvas.drawText(
            "Responden: ${data.totalResponden}   |   Kepuasan: ${data.kepuasanRate.toInt()}%   |   Keramahan Staf: ${data.keramahanRate.toInt()}%",
            56f,
            y + 60f,
            whiteSub
        )
        y += 92f

        // Sekar Insight
        canvas.drawText("Ringkasan Cerdas SISEKAR:", 40f, y, sectionPaint)
        y += 14f
        y = drawWrappedText(canvas, safePdfText(data.sekarInsight, 520), 40f, y, 515f, bodyPaint, 14f)
        y += 14f

        // 9 Unsur Table
        canvas.drawText("Rincian 9 Unsur Pelayanan Publik:", 40f, y, sectionPaint)
        y += 14f
        val rowBorderPaint = Paint().apply { color = border; strokeWidth = 0.8f }
        val emeraldPaint = Paint(boldBodyPaint).apply { color = emerald }

        data.unsurScores.forEach { unsur ->
            canvas.drawText("${safePdfText(unsur.code, 8)}  ${safePdfText(unsur.publicLabel, 64)}", 44f, y, boldBodyPaint)
            canvas.drawText(
                "Skor: ${String.format(Locale("id", "ID"), "%.2f", unsur.avgScore)} / 4.00",
                330f,
                y,
                bodyPaint
            )
            canvas.drawText(
                "IKM: ${String.format(Locale("id", "ID"), "%.1f", unsur.ikmScore)} (${unsur.satisfiedPct.toInt()}% puas)",
                430f,
                y,
                emeraldPaint
            )
            y += 6f
            canvas.drawLine(40f, y, 555f, y, rowBorderPaint)
            y += 15f
        }

        if (data.unitHighlights.isNotEmpty() && y < 740f) {
            y += 10f
            canvas.drawText("Peringkat Unit Layanan Terbaik:", 40f, y, sectionPaint)
            y += 15f
            data.unitHighlights.take(5).forEachIndexed { idx, unit ->
                if (y < 785f) {
                    canvas.drawText("#${idx + 1}  ${safePdfText(unit.unit, 48)}", 44f, y, boldBodyPaint)
                    canvas.drawText("${unit.responden} resp.", 350f, y, bodyPaint)
                    canvas.drawText(
                        "IKM ${String.format(Locale("id", "ID"), "%.2f", unit.avgIkm)} (Mutu ${safePdfText(unit.mutuGrade, 6)})",
                        430f,
                        y,
                        emeraldPaint
                    )
                    y += 15f
                }
            }
        }

        // Footer
        val footerY = 810f
        canvas.drawLine(40f, footerY - 12f, 555f, footerY - 12f, rowBorderPaint)
        canvas.drawText(
            "Jaminan Privasi Mutlak (Zero PII): Dokumen ini hanya memuat statistik agregat tanpa identitas pasien.",
            40f,
            footerY,
            subtitlePaint
        )

        doc.finishPage(page)

        val outFile = CyberSecurityGuard.resolveConfinedReportFile(
            context.cacheDir,
            "Ringkasan_Eksekutif_SISEKAR_RSUD_Aeramo.pdf"
        )
        FileOutputStream(outFile).use { fos ->
            doc.writeTo(fos)
        }
        doc.close()
        return outFile
    }

    fun printPdf(context: Context, data: PublicShowcaseData) {
        val pdfFile = buildPdfFile(context, data)
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("Ringkasan_Eksekutif_SISEKAR_Aeramo.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    pdfFile.inputStream().use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed("Gagal menulis berkas PDF.")
                }
            }
        }
        printManager.print("Ringkasan Eksekutif SISEKAR RSUD Aeramo", adapter, null)
    }

    fun sharePdf(context: Context, data: PublicShowcaseData) {
        runCatching {
            val pdfFile = buildPdfFile(context, data)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Ringkasan Eksekutif IKM • RSUD Aeramo")
                putExtra(Intent.EXTRA_TEXT, "Terlampir Ringkasan Eksekutif Indeks Kepuasan Masyarakat RSUD Aeramo Kabupaten Nagekeo (Zero PII).")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Bagikan Laporan PDF RSUD Aeramo"))
        }
    }

    private fun drawWrappedText(
        canvas: android.graphics.Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ): Float {
        var y = startY
        val words = text.split(" ")
        var line = StringBuilder()
        for (w in words) {
            val test = if (line.isEmpty()) w else "$line $w"
            if (paint.measureText(test) > maxWidth) {
                canvas.drawText(line.toString(), x, y, paint)
                y += lineHeight
                line = StringBuilder(w)
            } else {
                line = StringBuilder(test)
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line.toString(), x, y, paint)
            y += lineHeight
        }
        return y
    }
}
