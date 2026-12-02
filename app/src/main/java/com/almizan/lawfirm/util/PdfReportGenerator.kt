package com.almizan.lawfirm.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.almizan.lawfirm.data.local.entity.CaseEntity
import com.almizan.lawfirm.data.local.entity.FeePaymentEntity
import com.almizan.lawfirm.data.local.entity.SessionEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfReportGenerator {

    fun generateAndShareCasePdf(
        context: Context,
        caseEntity: CaseEntity,
        sessions: List<SessionEntity>,
        payments: List<FeePaymentEntity>
    ) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val headerBgPaint = Paint().apply { color = Color.parseColor("#1A237E") }
        val goldPaint = Paint().apply {
            color = Color.parseColor("#C5A059")
            strokeWidth = 3f
        }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val sectionTitlePaint = Paint().apply {
            color = Color.parseColor("#1A237E")
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 12f
            textAlign = Paint.Align.RIGHT
        }

        // Header Banner
        canvas.drawRect(0f, 0f, 595f, 90f, headerBgPaint)
        canvas.drawLine(0f, 90f, 595f, 90f, goldPaint)
        canvas.drawText("مكتب الميزان للمحاماة والاستشارات القانونية", 560f, 40f, titlePaint)
        titlePaint.textSize = 13f
        canvas.drawText("تقرير ملف قضية تفصيلي - رقم: ${caseEntity.caseNumber}", 560f, 68f, titlePaint)

        var y = 125f
        val rightX = 560f

        // Case Info
        canvas.drawText("أولاً: البيانات الأساسية للقضية", rightX, y, sectionTitlePaint)
        y += 24f
        canvas.drawText("نوع القضية: ${caseEntity.caseType}  |  الحالة: ${caseEntity.status}", rightX, y, bodyPaint)
        y += 20f
        canvas.drawText("المحكمة: ${caseEntity.courtName} - الدائرة: ${caseEntity.circuit}", rightX, y, bodyPaint)
        y += 20f
        canvas.drawText("اسم الموكل: ${caseEntity.clientName} (${caseEntity.clientRole})", rightX, y, bodyPaint)
        y += 20f
        canvas.drawText("اسم الخصم: ${caseEntity.opponentName}", rightX, y, bodyPaint)
        y += 20f
        if (caseEntity.subject.isNotBlank()) {
            canvas.drawText("موضوع الدعوى: ${caseEntity.subject}", rightX, y, bodyPaint)
            y += 24f
        }

        canvas.drawLine(35f, y, 560f, y, goldPaint)
        y += 25f

        // Financial Summary
        val totalPaid = payments.sumOf { it.amount }
        val remaining = caseEntity.totalAgreedFee - totalPaid
        canvas.drawText("ثانياً: البيان المالي والأتعاب", rightX, y, sectionTitlePaint)
        y += 24f
        canvas.drawText(
            "إجمالي الأتعاب: ${caseEntity.totalAgreedFee}  |  المدفوع: $totalPaid  |  المتبقي: $remaining",
            rightX, y, bodyPaint
        )
        y += 25f
        canvas.drawLine(35f, y, 560f, y, goldPaint)
        y += 25f

        // Sessions Log
        canvas.drawText("ثالثاً: سجل الجلسات القضائية (${sessions.size} جلسات)", rightX, y, sectionTitlePaint)
        y += 24f
        val sdf = SimpleDateFormat("yyyy/MM/dd", Locale("ar"))

        for (session in sessions.take(10)) {
            if (y > 780f) break
            val dateStr = sdf.format(Date(session.sessionDateMillis))
            canvas.drawText("• تاريخ الجلسة: $dateStr", rightX, y, sectionTitlePaint.apply { textSize = 12f })
            y += 18f
            canvas.drawText("  ما تم في الجلسة: ${session.whatHappened.take(75)}", rightX, y, bodyPaint)
            y += 18f
            canvas.drawText("  المطلوب للجلسة القادمة: ${session.requiredForNext.take(75)}", rightX, y, bodyPaint)
            y += 24f
        }

        pdfDocument.finishPage(page)

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val pdfFile = File(reportsDir, "Case_Report_${caseEntity.caseNumber.replace("/", "_")}.pdf")
        FileOutputStream(pdfFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "مشاركة تقرير القضية PDF"))
    }
}
