package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.LessonDayEntity
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin

object PdfGenerator {

    fun generateAndShareCertificatePdf(
        context: Context,
        studentName: String,
        scorePercent: Int,
        certificateId: String,
        dateText: String
    ): Result<File> = runCatching {
        val pageWidth = 842 // Landscape A4 in points (72 dpi)
        val pageHeight = 595
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        drawLandscapeCertificate(
            context = context,
            canvas = canvas,
            width = pageWidth.toFloat(),
            height = pageHeight.toFloat(),
            studentName = studentName,
            scorePercent = scorePercent,
            certificateId = certificateId,
            dateText = dateText
        )

        document.finishPage(page)
        val outDir = File(context.filesDir, "certificates").apply { mkdirs() }
        val safeId = certificateId.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val file = File(outDir, "Lexora_Certificate_${safeId}.pdf")
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()

        sharePdfFile(context, file, "Lexora Achievement Certificate")
        file
    }

    fun generateAndShareLessonPdf(
        context: Context,
        day: LessonDayEntity
    ): Result<File> = runCatching {
        val pageWidth = 595 // Portrait A4
        val pageHeight = 842
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val serif = ResourcesCompat.getFont(context, R.font.fraunces) ?: Typeface.SERIF
        val sans = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF
        val mono = ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE

        // Background
        canvas.drawColor(Color.WHITE)
        val headerPaint = Paint().apply { color = Color.parseColor("#F5F2FF") }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 120f, headerPaint)

        // Logo
        BitmapFactory.decodeResource(context.resources, R.drawable.lexora_mark)?.let { logo ->
            canvas.drawBitmap(logo, null, RectF(40f, 32f, 76f, 68f), Paint(Paint.FILTER_BITMAP_FLAG))
        }

        val wordmarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(sans, Typeface.BOLD)
            textSize = 22f
            color = Color.parseColor("#4930D9")
        }
        canvas.drawText("lexora", 86f, 58f, wordmarkPaint)

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = mono
            textSize = 11f
            color = Color.parseColor("#4930D9")
        }
        canvas.drawText("PHASE ${day.phaseNumber} · DAY ${day.dayNumber} · [${day.cefrRange}]", 40f, 96f, badgePaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = serif
            textSize = 24f
            color = Color.parseColor("#17143B")
        }
        var y = 164f
        y = drawWrappedText(canvas, day.title, 40f, y, 515f, 30f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sans
            textSize = 12f
            color = Color.parseColor("#4E4A75")
        }
        y += 12f
        y = drawWrappedText(canvas, day.summary, 40f, y, 515f, 18f, subPaint)

        val linePaint = Paint().apply {
            color = Color.parseColor("#D9CFFF")
            strokeWidth = 1f
        }
        y += 18f
        canvas.drawLine(40f, y, 555f, y, linePaint)

        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(sans, Typeface.BOLD)
            textSize = 12f
            color = Color.parseColor("#4930D9")
            letterSpacing = 0.08f
        }
        y += 28f
        canvas.drawText("KEY TOPICS", 40f, y, headingPaint)
        y += 20f
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sans
            textSize = 12.5f
            color = Color.parseColor("#17143B")
        }
        day.topicsCsv.split(",").forEach { topic ->
            val clean = topic.trim()
            if (clean.isNotEmpty()) {
                y = drawWrappedText(canvas, "• $clean", 48f, y, 500f, 18f, bodyPaint)
                y += 4f
            }
        }

        y += 18f
        canvas.drawText("TEACHER'S DESK NOTES", 40f, y, headingPaint)
        y += 22f
        y = drawWrappedText(canvas, day.classNotes, 40f, y, 515f, 20f, bodyPaint)

        // Footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sans
            textSize = 10f
            color = Color.parseColor("#4E4A75")
        }
        canvas.drawLine(40f, 790f, 555f, 790f, linePaint)
        canvas.drawText("Lexora · 30-Day English Grammar Course · Study Guide", 40f, 812f, footerPaint)

        document.finishPage(page)
        val outDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val file = File(outDir, "Lexora_Day_${day.dayNumber}_Study_Guide.pdf")
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()

        sharePdfFile(context, file, day.pdfTitle)
        file
    }

    private fun drawLandscapeCertificate(
        context: Context,
        canvas: Canvas,
        width: Float,
        height: Float,
        studentName: String,
        scorePercent: Int,
        certificateId: String,
        dateText: String
    ) {
        val serif = ResourcesCompat.getFont(context, R.font.fraunces) ?: Typeface.SERIF
        val sans = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF
        val mono = ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE

        // Pure crisp white background (no marble backdrop)
        canvas.drawColor(Color.WHITE)

        // Subtle outer border frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#E3DFEA")
            strokeWidth = 1.2f
        }
        canvas.drawRect(18f, 18f, width - 18f, height - 18f, framePaint)

        // Golden sweeping wave accents along left side (inspired by supplied layout)
        val waveBackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader = LinearGradient(
                0f, 0f, width * 0.28f, height,
                intArrayOf(Color.parseColor("#8C621B"), Color.parseColor("#D8AC4E"), Color.parseColor("#F4DF9B")),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
            alpha = 95
        }
        val wave1 = Path().apply {
            moveTo(0f, 0f)
            lineTo(width * 0.16f, 0f)
            cubicTo(width * 0.06f, height * 0.28f, width * 0.17f, height * 0.62f, width * 0.29f, height)
            lineTo(width * 0.16f, height)
            cubicTo(width * 0.08f, height * 0.72f, 0f, height * 0.42f, 0f, height * 0.18f)
            close()
        }
        canvas.drawPath(wave1, waveBackPaint)

        val waveRibbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#B5892E")
            strokeWidth = 1.6f
            alpha = 180
        }
        for (i in 0 until 7) {
            val offset = i * 7.5f
            val ribbon = Path().apply {
                moveTo(width * 0.13f - offset * 0.5f, 0f)
                cubicTo(
                    -10f + offset, height * 0.30f,
                    width * 0.22f - offset * 0.4f, height * 0.64f,
                    width * 0.27f + offset * 0.35f, height
                )
            }
            canvas.drawPath(ribbon, waveRibbonPaint)
        }

        val contentCenterX = width * 0.57f

        // Top Lexora Logo + lowercase "lexora" wordmark
        val logoBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.lexora_mark)
        if (logoBitmap != null) {
            canvas.drawBitmap(logoBitmap, null, RectF(contentCenterX - 66f, 44f, contentCenterX - 28f, 82f), Paint(Paint.FILTER_BITMAP_FLAG))
        }
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(sans, Typeface.BOLD)
            textSize = 27f
            color = Color.parseColor("#4930D9")
        }
        canvas.drawText("lexora", contentCenterX - 18f, 72f, brandPaint)

        // CERTIFICATE OF ACHIEVEMENT
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = serif
            textSize = 42f
            color = Color.parseColor("#17143B")
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.14f
        }
        canvas.drawText("CERTIFICATE", contentCenterX, 152f, titlePaint)

        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B5B2C6")
            strokeWidth = 1f
        }
        val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sans
            textSize = 14f
            color = Color.parseColor("#17143B")
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.22f
        }
        canvas.drawLine(contentCenterX - 220f, 178f, contentCenterX - 108f, 178f, rulePaint)
        canvas.drawText("OF ACHIEVEMENT", contentCenterX, 183f, subHeaderPaint)
        canvas.drawLine(contentCenterX + 108f, 178f, contentCenterX + 220f, 178f, rulePaint)

        // Course badge
        val presentedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sans
            textSize = 12f
            color = Color.parseColor("#4E4A75")
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.08f
        }
        canvas.drawText("THIS CERTIFIES THAT", contentCenterX, 224f, presentedPaint)

        // Verified Student Name
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(serif, Typeface.ITALIC)
            textSize = 44f
            color = Color.parseColor("#17143B")
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(studentName, contentCenterX, 278f, namePaint)
        canvas.drawLine(contentCenterX - 225f, 298f, contentCenterX + 225f, 298f, rulePaint)

        // Body statement referencing verified score & course name
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sans
            textSize = 13f
            color = Color.parseColor("#3E3B5E")
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "has successfully completed all 30 days of the",
            contentCenterX, 330f, bodyPaint
        )
        val coursePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(sans, Typeface.BOLD)
            textSize = 15f
            color = Color.parseColor("#4930D9")
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "30-Day English Grammar Course",
            contentCenterX, 354f, coursePaint
        )
        canvas.drawText(
            "with a verified final examination score of $scorePercent%.",
            contentCenterX, 378f, bodyPaint
        )

        // Date column
        val metaLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sans
            textSize = 11f
            color = Color.parseColor("#17143B")
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.16f
        }
        val metaValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = mono
            textSize = 12.5f
            color = Color.parseColor("#3E3B5E")
            textAlign = Paint.Align.CENTER
        }

        val dateX = contentCenterX - 185f
        val sigX = contentCenterX - 12f
        val sealX = width - 122f
        val sealY = 472f

        canvas.drawText("DATE", dateX, 444f, metaLabelPaint)
        canvas.drawText(dateText, dateX, 478f, metaValPaint)
        canvas.drawLine(dateX - 62f, 492f, dateX + 62f, 492f, rulePaint)

        // Certificate ID below date
        val idPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = mono
            textSize = 10f
            color = Color.parseColor("#4930D9")
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("ID: $certificateId", dateX, 514f, idPaint)

        // Authorized signature column with cleaned transparent digitized ink signature
        canvas.drawText("AUTHORIZED SIGNATURE", sigX, 444f, metaLabelPaint)
        val sigBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.lexora_signature)
        if (sigBitmap != null) {
            val maxW = 148f
            val aspect = sigBitmap.height.toFloat() / sigBitmap.width.coerceAtLeast(1)
            val drawH = (maxW * aspect).coerceAtMost(66f)
            val drawW = drawH / aspect
            val dest = RectF(sigX - drawW / 2f, 452f, sigX + drawW / 2f, 452f + drawH)
            canvas.drawBitmap(sigBitmap, null, dest, Paint(Paint.FILTER_BITMAP_FLAG))
        }
        canvas.drawLine(sigX - 78f, 516f, sigX + 78f, 516f, rulePaint)
        val sigSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sans
            textSize = 9.5f
            color = Color.parseColor("#4E4A75")
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Lexora Academic Board", sigX, 532f, sigSub)

        // Embossed gold seal
        drawGoldSeal(canvas, sealX, sealY, 54f, serif)
    }

    private fun drawGoldSeal(canvas: Canvas, cx: Float, cy: Float, radius: Float, serif: Typeface) {
        val outerPath = Path()
        val teeth = 36
        for (i in 0 until teeth * 2) {
            val r = if (i % 2 == 0) radius else radius * 0.91f
            val angle = Math.toRadians((i * 360.0) / (teeth * 2))
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) outerPath.moveTo(x, y) else outerPath.lineTo(x, y)
        }
        outerPath.close()

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2A000000")
        }
        canvas.save()
        canvas.translate(2f, 4f)
        canvas.drawPath(outerPath, shadowPaint)
        canvas.restore()

        val sealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - radius * 0.25f, cy - radius * 0.25f, radius * 1.3f,
                intArrayOf(Color.parseColor("#FCE79A"), Color.parseColor("#CFA139"), Color.parseColor("#8F671B")),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(outerPath, sealPaint)

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#8B6419")
            strokeWidth = 1.4f
        }
        canvas.drawCircle(cx, cy, radius * 0.72f, ringPaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(serif, Typeface.BOLD)
            textSize = 9.5f
            color = Color.parseColor("#543A0C")
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.08f
        }
        canvas.drawText("VERIFIED", cx, cy - 3f, labelPaint)
        canvas.drawText("LEXORA", cx, cy + 10f, labelPaint)
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        lineHeight: Float,
        paint: Paint
    ): Float {
        var y = startY
        val words = text.split(" ")
        var currentLine = ""
        for (word in words) {
            val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(candidate) <= maxWidth) {
                currentLine = candidate
            } else {
                canvas.drawText(currentLine, x, y, paint)
                y += lineHeight
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty()) {
            canvas.drawText(currentLine, x, y, paint)
            y += lineHeight
        }
        return y
    }

    private fun sharePdfFile(context: Context, file: File, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Export $title").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }
    }
}
