package com.example.cvshealth.report

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.cvshealth.data.CvSHealthDatabase
import com.example.cvshealth.data.IntakeLog
import com.example.cvshealth.data.IntakeStatus
import com.example.cvshealth.data.Medication
import com.example.cvshealth.data.MetricEntry
import com.example.cvshealth.data.MetricType
import com.example.cvshealth.data.ReferenceValue
import com.example.cvshealth.data.StockMove
import com.example.cvshealth.data.Target
import kotlinx.coroutines.flow.first
import org.dhatim.fastexcel.Workbook
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Locale

/** Dönem raporu verisi (PDF + Excel ortak beslemesi). */
data class ComplianceRow(
    val medication: Medication,
    val taken: Int,
    val skipped: Int,
    val snoozed: Int,
    val missed: Int,
    val percent: Double
)

data class RangeReport(
    val from: Long,
    val to: Long,
    val metrics: List<MetricEntry>,
    val logs: List<IntakeLog>,
    val medNames: Map<Long, String>,
    val references: Map<MetricType, ReferenceValue?>,
    val targets: Map<MetricType, Target?>,
    val compliance: List<ComplianceRow>,
    val stockMoves: List<StockMove>,
    val medications: List<Medication>
) {
    fun isOutOfRange(entry: MetricEntry): Boolean {
        if (entry.type == MetricType.WEIGHT) {
            val t = targets[entry.type] ?: return false
            return entry.value < t.lowTarget || entry.value > t.highTarget
        }
        val ref = references[entry.type]
        val tgt = targets[entry.type]
        val outRef = ref != null && (entry.value < ref.lowValue || entry.value > ref.highValue)
        val outTgt = tgt != null && (entry.value < tgt.lowTarget || entry.value > tgt.highTarget)
        return outRef || outTgt
    }
}

object ReportGenerator {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    suspend fun collect(db: CvSHealthDatabase, from: Long, to: Long): RangeReport {
        val metrics = MetricType.values().flatMap { type ->
            db.metricEntryDao().observeByTypeInRange(type, from, to).first()
        }.sortedBy { it.measuredAt }
        val logs = db.intakeLogDao().observeInRange(from, to).first()
        val medications = db.medicationDao().observeAll().first()
        val medNames = medications.associate { it.id to it.name }
        val references = MetricType.values().associateWith { type ->
            db.referenceValueDao().getByMetric(type).firstOrNull { it.ageGroup.isBlank() }
                ?: db.referenceValueDao().getByMetric(type).firstOrNull()
        }
        val targets = MetricType.values().associateWith { type ->
            db.targetDao().activeForMetric(type)
        }
        val compliance = medications.map { med ->
            val mine = logs.filter { it.medicationId == med.id }
            val taken = mine.count { it.status == IntakeStatus.TAKEN }
            val total = mine.size
            ComplianceRow(
                medication = med,
                taken = taken,
                skipped = mine.count { it.status == IntakeStatus.SKIPPED },
                snoozed = mine.count { it.status == IntakeStatus.SNOOZED },
                missed = mine.count { it.status == IntakeStatus.MISSED },
                percent = if (total == 0) 0.0 else taken * 100.0 / total
            )
        }
        val moves = medications.flatMap { med ->
            db.stockMoveDao().observeByMedication(med.id).first()
        }.filter { it.createdAt in from..to }
        return RangeReport(from, to, metrics, logs, medNames, references, targets, compliance, moves, medications)
    }

    fun fileName(from: Long, to: Long, extension: String): String =
        "cvshealth_raporu_${dateFormat.format(from)}_${dateFormat.format(to)}.$extension"

    private fun metricLabel(type: MetricType): String = when (type) {
        MetricType.GLUCOSE -> "Şeker"
        MetricType.SYSTOLIC -> "B.Tansiyon (Sistolik)"
        MetricType.DIASTOLIC -> "K.Tansiyon (Diastolik)"
        MetricType.WATER -> "Su"
        MetricType.WEIGHT -> "Kilo"
    }

    private fun RangeReport.lines(): List<String> {
        val out = mutableListOf<String>()
        out += "CvSHealth Raporu"
        out += "Dönem: ${dateFormat.format(from)} - ${dateFormat.format(to)}"
        out += "Not: Bu rapor tıbbi değerlendirme değildir; doktorunuza danışın."
        out += ""

        out += "== Özet =="
        val takenTotal = logs.count { it.status == IntakeStatus.TAKEN }
        out += "Toplam planlanan alım: ${logs.size} | Alınan: $takenTotal | " +
            "Uyum: ${if (logs.isEmpty()) "0" else String.format(Locale.getDefault(), "%.1f", takenTotal * 100.0 / logs.size)}%"
        out += "Ölçüm sayısı: ${metrics.size}, referans/hedef dışı: ${metrics.count { isOutOfRange(it) }}"
        val weights = metrics.filter { it.type == MetricType.WEIGHT }.sortedBy { it.measuredAt }
        if (weights.size >= 2) {
            out += "Kilo değişimi: ${weights.first().value} -> ${weights.last().value} kg " +
                String.format(Locale.getDefault(), "(%+.1f kg)", weights.last().value - weights.first().value)
        }
        out += ""

        out += "== Ölçümler =="
        if (metrics.isEmpty()) out += "(kayıt yok)"
        metrics.sortedByDescending { it.measuredAt }.forEach { e ->
            val durum = if (isOutOfRange(e)) " [hedef/ref dışı]" else ""
            out += "${dateTimeFormat.format(e.measuredAt)} | ${metricLabel(e.type)} | ${e.value} ${e.unit}$durum" +
                if (e.contextNote.isNotBlank()) " | ${e.contextNote}" else ""
        }
        out += ""

        out += "== İlaç uyumu =="
        if (logs.isEmpty()) out += "(kayıt yok)"
        compliance.forEach { c ->
            out += "${c.medication.name}: alınan ${c.taken}, atlanan ${c.skipped}, " +
                "ertelenen ${c.snoozed}, kaçırılan ${c.missed} | uyum %${String.format(Locale.getDefault(), "%.1f", c.percent)}"
        }
        out += ""

        out += "== Stok =="
        medications.forEach { med ->
            val myMoves = stockMoves.filter { it.medicationId == med.id }
            val refill = myMoves.filter { it.reason == com.example.cvshealth.data.StockMoveReason.REFILL }
                .sumOf { it.changeAmount }
            val used = -myMoves.filter { it.reason == com.example.cvshealth.data.StockMoveReason.USE }
                .sumOf { it.changeAmount }
            var stockLine = "${med.name}: dönem sonu stok ${med.currentStock} ${med.unit}" +
                " (min ${med.minStock}, max ${med.maxStock}) | dönemde ikmal +$refill, kullanım -$used"
            if (med.currentStock <= med.minStock) stockLine += " [STOK AZ]"
            if (med.maxStock > 0.0 && med.currentStock > med.maxStock) stockLine += " [STOK FAZLA]"
            out += stockLine
        }
        return out
    }

    fun writePdf(context: Context, report: RangeReport): File {
        val dir = File(context.filesDir, "reports").apply { mkdirs() }
        val file = File(dir, fileName(report.from, report.to, "pdf"))
        val document = PdfDocument()
        val paint = Paint().apply { textSize = 11f; isAntiAlias = true }
        val boldPaint = Paint(paint).apply { isFakeBoldText = true; textSize = 16f }
        val pageWidth = 595
        val pageHeight = 842
        var pageNumber = 1
        var page = document.startPage(
            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        )
        fun newPage() {
            document.finishPage(page)
            pageNumber++
            page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        }
        var y = 48f
        report.lines().forEachIndexed { index, line ->
            if (y > pageHeight - 48f) { newPage(); y = 48f }
            val p = if (index == 0) boldPaint else paint
            // Uzun satırları kabaca kırp (PDF'de taşmayı önle)
            val shown = if (line.length > 108) line.substring(0, 108) + "…" else line
            page.canvas.drawText(shown, 40f, y, p)
            y += if (index == 0) 26f else 16f
        }
        document.finishPage(page)
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()
        return file
    }

    fun writeExcel(context: Context, report: RangeReport): File {
        val dir = File(context.filesDir, "reports").apply { mkdirs() }
        val file = File(dir, fileName(report.from, report.to, "xlsx"))
        FileOutputStream(file).use { fos ->
            Workbook(fos, "CvSHealth", "1.0").use { wb ->
            val summary = wb.newWorksheet("Özet")
            summary.value(0, 0, "CvSHealth Raporu")
            summary.value(1, 0, "Dönem başlangıç")
            summary.value(1, 1, dateFormat.format(report.from))
            summary.value(2, 0, "Dönem bitiş")
            summary.value(2, 1, dateFormat.format(report.to))
            summary.value(3, 0, "Not")
            summary.value(3, 1, "Tıbbi değerlendirme değildir; doktorunuza danışın.")
            val takenTotal = report.logs.count { it.status == IntakeStatus.TAKEN }
            summary.value(4, 0, "Planlanan alım")
            summary.value(4, 1, report.logs.size)
            summary.value(5, 0, "Alınan")
            summary.value(5, 1, takenTotal)

            val metricsSheet = wb.newWorksheet("Ölçümler")
            metricsSheet.value(0, 0, "Tarih"); metricsSheet.value(0, 1, "Tür")
            metricsSheet.value(0, 2, "Değer"); metricsSheet.value(0, 3, "Birim")
            metricsSheet.value(0, 4, "Durum"); metricsSheet.value(0, 5, "Not")
            report.metrics.sortedByDescending { it.measuredAt }.forEachIndexed { i, e ->
                val r = i + 1
                metricsSheet.value(r, 0, dateTimeFormat.format(e.measuredAt))
                metricsSheet.value(r, 1, metricLabel(e.type))
                metricsSheet.value(r, 2, e.value)
                metricsSheet.value(r, 3, e.unit)
                metricsSheet.value(r, 4, if (report.isOutOfRange(e)) "hedef/ref dışı" else "normal")
                metricsSheet.value(r, 5, e.contextNote)
            }

            val complianceSheet = wb.newWorksheet("İlaç Uyumu")
            complianceSheet.value(0, 0, "İlaç"); complianceSheet.value(0, 1, "Alınan")
            complianceSheet.value(0, 2, "Atlanan"); complianceSheet.value(0, 3, "Ertelenen")
            complianceSheet.value(0, 4, "Kaçırılan"); complianceSheet.value(0, 5, "Uyum %")
            report.compliance.forEachIndexed { i, c ->
                val r = i + 1
                complianceSheet.value(r, 0, c.medication.name)
                complianceSheet.value(r, 1, c.taken)
                complianceSheet.value(r, 2, c.skipped)
                complianceSheet.value(r, 3, c.snoozed)
                complianceSheet.value(r, 4, c.missed)
                complianceSheet.value(r, 5, c.percent)
            }

            val stockSheet = wb.newWorksheet("Stok")
            stockSheet.value(0, 0, "İlaç"); stockSheet.value(0, 1, "Dönem sonu stok")
            stockSheet.value(0, 2, "Birim"); stockSheet.value(0, 3, "Min"); stockSheet.value(0, 4, "Max")
            report.medications.forEachIndexed { i, med ->
                val r = i + 1
                stockSheet.value(r, 0, med.name)
                stockSheet.value(r, 1, med.currentStock)
                stockSheet.value(r, 2, med.unit)
                stockSheet.value(r, 3, med.minStock)
                stockSheet.value(r, 4, med.maxStock)
            }
            }
        }
        return file
    }
}
