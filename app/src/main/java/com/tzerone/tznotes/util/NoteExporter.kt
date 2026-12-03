package com.tzerone.tznotes.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.tzerone.tznotes.R
import com.tzerone.tznotes.model.Note
import com.tzerone.tznotes.model.PdfTheme
import java.io.File
import java.io.FileOutputStream

object NoteExporter {
    private fun sanitizeFilename(name: String?): String {
        val cleaned = (name ?: "Untitled")
            .replace(Regex("[\\\\/:*?\"<>|]+"), " ")
            .trim()
            .take(80)
        return cleaned.ifEmpty { "Untitled" }
    }

    fun buildTxtContent(note: Note): String {
        val lines = mutableListOf<String>()
        lines.add(note.title.trim().ifEmpty { "Untitled" })
        val label = note.label
        if (label != null && label.text.isNotEmpty()) {
            lines.add("[${label.text}]")
        }
        lines.add("")
        lines.add(note.previewBody())
        lines.add("")
        lines.add("© TZ Notes")
        return lines.joinToString("\n")
    }

    fun exportTxtAndShare(context: Context, note: Note): Result<File> {
        return try {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "${sanitizeFilename(note.title)}.txt")
            file.writeText(buildTxtContent(note), Charsets.UTF_8)
            shareFile(context, file, "text/plain")
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun exportPdfAndShare(context: Context, note: Note, theme: PdfTheme): Result<File> {
        return try {
            val isDark = theme == PdfTheme.DARK
            val pageBg = if (isDark) Color.parseColor("#0D0E11") else Color.WHITE
            val headerBg = if (isDark) Color.parseColor("#08090B") else Color.parseColor("#EFEFF3")
            val textColor = if (isDark) Color.parseColor("#ECECEF") else Color.parseColor("#16171C")
            val mutedColor = if (isDark) Color.parseColor("#8B8C96") else Color.parseColor("#6B6C76")
            val headerTextColor = if (isDark) Color.WHITE else Color.parseColor("#16171C")

            // A4 in points (595 x 842)
            val pageW = 595
            val pageH = 842
            val margin = 48f
            val headerH = 76f
            val footerH = 40f
            val contentW = (pageW - margin * 2).toInt()

            val pdf = PdfDocument()
            var pageNum = 1

            fun startNewPage(drawBrandHeader: Boolean): PdfDocument.Page {
                val info = PdfDocument.PageInfo.Builder(pageW, pageH, pageNum++).create()
                val page = pdf.startPage(info)
                val c = page.canvas

                // Background
                val bgPaint = Paint().apply { color = pageBg; style = Paint.Style.FILL }
                c.drawRect(0f, 0f, pageW.toFloat(), pageH.toFloat(), bgPaint)

                // Header bar
                val hdrPaint = Paint().apply { color = headerBg; style = Paint.Style.FILL }
                c.drawRect(0f, 0f, pageW.toFloat(), headerH, hdrPaint)

                if (drawBrandHeader) {
                    val drawable = ContextCompat.getDrawable(context, R.drawable.ic_brand_mark)?.mutate()
                    if (drawable != null) {
                        drawable.setTint(headerTextColor)
                        drawable.setBounds(margin.toInt(), 21, (margin + 34).toInt(), 55)
                        drawable.draw(c)
                    }
                    val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = headerTextColor
                        textSize = 15f
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    }
                    c.drawText("TZ Notes", margin + 44f, 43f, brandPaint)
                }

                // Footer
                val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = mutedColor
                    textSize = 8.5f
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                }
                c.drawText("© TZ Notes", pageW / 2f, pageH - footerH / 2f + 3f, footerPaint)
                return page
            }

            var page = startNewPage(drawBrandHeader = true)
            var canvas: Canvas = page.canvas
            var y = headerH + 34f
            val maxY = pageH - footerH - 14f

            // Optional label pill
            val label = note.label
            if (label != null && label.text.isNotEmpty()) {
                val borderHex = try {
                    Color.parseColor(label.border)
                } catch (_: Exception) {
                    Color.parseColor("#8B5CF6")
                }
                val labelText = label.text.uppercase()
                val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = borderHex
                    textSize = 9.5f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                val padX = 8f
                val labelW = lp.measureText(labelText) + padX * 2
                val labelH = 18f
                val rect = RectF(margin, y, margin + labelW, y + labelH)
                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isDark) Color.parseColor("#1A1B21") else Color.parseColor("#F5F5F8")
                    style = Paint.Style.FILL
                }
                val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = borderHex
                    style = Paint.Style.STROKE
                    strokeWidth = 1f
                }
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                canvas.drawRoundRect(rect, 5f, 5f, strokePaint)
                canvas.drawText(labelText, margin + padX, y + 12.5f, lp)
                y += labelH + 16f
            }

            // Title (StaticLayout supports full Unicode / Bengali)
            val titleStr = note.title.trim().ifEmpty { "Untitled" }
            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor
                textSize = 20f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val titleLayout = StaticLayout.Builder
                .obtain(titleStr, 0, titleStr.length, titlePaint, contentW)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(4f, 1f)
                .build()

            for (i in 0 until titleLayout.lineCount) {
                val lineH = (titleLayout.getLineBottom(i) - titleLayout.getLineTop(i)).toFloat()
                if (y + lineH > maxY) {
                    pdf.finishPage(page)
                    page = startNewPage(drawBrandHeader = false)
                    canvas = page.canvas
                    y = headerH + 34f
                }
                canvas.save()
                canvas.translate(margin, y - titleLayout.getLineTop(i))
                canvas.clipRect(0f, titleLayout.getLineTop(i).toFloat(), contentW.toFloat(), titleLayout.getLineBottom(i).toFloat())
                titleLayout.draw(canvas)
                canvas.restore()
                y += lineH
            }
            y += 10f

            // Divider
            val divPaint = Paint().apply { color = mutedColor; strokeWidth = 0.8f }
            canvas.drawLine(margin, y, pageW - margin, y, divPaint)
            y += 20f

            // Body (StaticLayout for full Unicode / Bengali wrapping)
            val bodyStr = note.previewBody().ifEmpty { "(This note is empty)" }
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor
                textSize = 11.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val bodyLayout = StaticLayout.Builder
                .obtain(bodyStr, 0, bodyStr.length, bodyPaint, contentW)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(4.5f, 1f)
                .build()

            for (i in 0 until bodyLayout.lineCount) {
                val lineTop = bodyLayout.getLineTop(i)
                val lineBottom = bodyLayout.getLineBottom(i)
                val lineH = (lineBottom - lineTop).toFloat()
                if (y + lineH > maxY) {
                    pdf.finishPage(page)
                    page = startNewPage(drawBrandHeader = false)
                    canvas = page.canvas
                    y = headerH + 34f
                }
                canvas.save()
                canvas.translate(margin, y - lineTop)
                canvas.clipRect(0f, lineTop.toFloat(), contentW.toFloat(), lineBottom.toFloat())
                bodyLayout.draw(canvas)
                canvas.restore()
                y += lineH
            }

            pdf.finishPage(page)

            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "${sanitizeFilename(note.title)}.pdf")
            FileOutputStream(file).use { out ->
                pdf.writeTo(out)
            }
            pdf.close()

            shareFile(context, file, "application/pdf")
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Save or share note").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
