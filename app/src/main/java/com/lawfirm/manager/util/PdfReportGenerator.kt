package com.lawfirm.manager.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.lawfirm.manager.data.local.entity.CaseEntity
import com.lawfirm.manager.data.local.entity.PaymentEntity
import com.lawfirm.manager.data.local.entity.SessionEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfReportGenerator {

    fun generateAndShareCaseReport(
        context: Context,
        officeName: String,
        caseEntity: CaseEntity,
        sessions: List<SessionEntity>,
        payments: List<PaymentEntity>,
        currency: String
    ) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val headerPaint = Paint().apply {
            color = Color.parseColor("#1A237E")
            style = Paint.Style.FILL
        }
        val goldPaint = Paint().apply {
            color = Color.parseColor("#C5A059")
            style = Paint.Style.FILL
        }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val sectionPaint = Paint().apply {
            color = Color.parseColor("#1A237E")
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#212121")
            textSize = 12f
            textAlign = Paint.Align.RIGHT
        }

        // Header Banner
        canvas.drawRect(0f, 0f, 595f, 90f, headerPaint)
        canvas.drawRect(0f, 90f, 595f, 95f, goldPaint)
        canvas.drawText(officeName, 555f, 40f, titlePaint)
        titlePaint.textSize = 14f
        canvas.drawText("تقرير ملف قضية رقم: ${caseEntity.caseNumber}", 555f, 68f, titlePaint)

        var y = 130f
        val xRight = 555f
        val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale("ar"))

        canvas.drawText("أولاً: البيانات الأساسية للقضية", xRight, y, sectionPaint)
        y += 25f
        canvas.drawText("نوع القضية: ${caseEntity.caseType} | الحالة: ${caseEntity.status}", xRight, y, bodyPaint)
        y += 20f
        canvas.drawText("المحكمة: ${caseEntity.courtName} - الدائرة: ${caseEntity.circuit}", xRight, y, bodyPaint)
        y += 20f
        canvas.drawText("الموكل: ${caseEntity.clientName} (${caseEntity.clientRole})", xRight, y, bodyPaint)
        y += 20f
        canvas.drawText("الخصم: ${caseEntity.opponentName}", xRight, y, bodyPaint)
        y += 20f
        canvas.drawText("موضوع الدعوى: ${caseEntity.subject}", xRight, y, bodyPaint)

        y += 35f
        canvas.drawText("ثانياً: الملخص المالي والأتعاب", xRight, y, sectionPaint)
        y += 25f
        val paid = payments.sumOf { it.amount }
        val remaining = (caseEntity.totalFees - paid).coerceAtLeast(0.0)
        canvas.drawText(
            "إجمالي الأتعاب: ${caseEntity.totalFees} $currency | المدفوع: $paid $currency | المتبقي: $remaining $currency",
            xRight,
            y,
            bodyPaint
        )

        y += 35f
        canvas.drawText("ثالثاً: سجل الجلسات (${sessions.size} جلسة)", xRight, y, sectionPaint)
        y += 25f

        for (s in sessions.take(10)) {
            if (y > 780f) break
            canvas.drawText("• تاريخ الجلسة: ${dateFormat.format(Date(s.sessionDateMillis))}", xRight, y, bodyPaint)
            y += 18f
            canvas.drawText("  ما تم: ${s.whatHappened.ifBlank { "-" }}", xRight, y, bodyPaint)
            y += 18f
            canvas.drawText("  المطلوب للقادمة: ${s.requiredForNext.ifBlank { "-" }}", xRight, y, bodyPaint)
            y += 24f
        }

        pdfDocument.finishPage(page)

        val exportDir = File(context.filesDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "Case_Report_${caseEntity.caseNumber}.pdf")
        FileOutputStream(file).use { pdfDocument.writeTo(it) }
        pdfDocument.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "مشاركة تقرير القضية PDF"))
    }
}
