package com.nexus.learning.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.nexus.learning.data.local.MistakeEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Creates a print-friendly worksheet first, followed by a separate answer section. */
class MistakePaperExporter(private val context: Context) {
    fun export(mistakes: List<MistakeEntity>): File {
        require(mistakes.isNotEmpty()) { "错题本为空，暂时无法生成练习卷。" }
        val document = PdfDocument()
        var pageNumber = 0
        var page: PdfDocument.Page? = null
        var canvas: Canvas? = null
        var cursor = MARGIN
        val bodyPaint = textPaint(11f, COLOR_INK)
        val mutedPaint = textPaint(9f, COLOR_MUTED)
        val headingPaint = textPaint(17f, COLOR_INK, bold = true)
        val labelPaint = textPaint(10f, COLOR_ACCENT, bold = true)

        fun startPage() {
            pageNumber += 1
            page = document.startPage(
                PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            )
            canvas = page!!.canvas
            cursor = MARGIN
        }

        fun finishPage() {
            val currentCanvas = canvas ?: return
            val footerPaint = textPaint(8f, COLOR_MUTED)
            currentCanvas.drawText("NEXUS  ·  错题回炉", MARGIN, PAGE_HEIGHT - 24f, footerPaint)
            currentCanvas.drawText("$pageNumber", PAGE_WIDTH - MARGIN - 18f, PAGE_HEIGHT - 24f, footerPaint)
            page?.let { document.finishPage(it) }
            page = null
            canvas = null
        }

        fun nextPage() {
            finishPage()
            startPage()
        }

        fun ensureSpace(height: Float) {
            if (cursor + height > CONTENT_BOTTOM) nextPage()
        }

        fun drawTextLine(text: String, paint: Paint, extraGap: Float = 5f) {
            val lineHeight = paint.textSize * 1.55f
            ensureSpace(lineHeight + extraGap)
            canvas!!.drawText(text, MARGIN, cursor + paint.textSize, paint)
            cursor += lineHeight + extraGap
        }

        fun drawParagraph(text: String, paint: TextPaint = bodyPaint, extraGap: Float = 9f) {
            val safeText = text.ifBlank { "（未填写）" }
            val layout = StaticLayout.Builder.obtain(
                safeText, 0, safeText.length, paint, (PAGE_WIDTH - MARGIN * 2).toInt()
            ).setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setIncludePad(false)
                .setLineSpacing(0f, 1.25f)
                .build()
            for (lineIndex in 0 until layout.lineCount) {
                val lineTop = layout.getLineTop(lineIndex)
                val lineBottom = layout.getLineBottom(lineIndex)
                val lineHeight = (lineBottom - lineTop).toFloat()
                ensureSpace(lineHeight)
                val line = safeText.substring(
                    layout.getLineStart(lineIndex), layout.getLineEnd(lineIndex)
                ).trimEnd('\n', '\r')
                val baselineOffset = (layout.getLineBaseline(lineIndex) - lineTop).toFloat()
                canvas!!.drawText(line, MARGIN, cursor + baselineOffset, paint)
                cursor += lineHeight
            }
            cursor += extraGap
        }

        fun drawRule() {
            ensureSpace(25f)
            val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_RULE
                strokeWidth = 0.8f
            }
            canvas!!.drawLine(MARGIN, cursor + 16f, PAGE_WIDTH - MARGIN, cursor + 16f, rulePaint)
            cursor += 25f
        }

        try {
            startPage()
            drawTextLine("N E X U S", labelPaint, 8f)
            drawTextLine("错题回炉练习卷", headingPaint, 5f)
            drawTextLine("生成日期：${SimpleDateFormat("yyyy年M月d日", Locale.CHINA).format(Date())}", mutedPaint, 14f)
            drawParagraph("本练习卷共 ${mistakes.size} 道错题。请先独立完成作答，再翻到文末核对参考解析。", bodyPaint, 12f)

            mistakes.forEachIndexed { index, mistake ->
                if (index > 0) nextPage()
                drawTextLine("第 ${index + 1} 题  ·  ${mistake.subject}", labelPaint, 4f)
                drawTextLine(mistake.title, headingPaint, 6f)
                if (mistake.knowledgeTags.isNotBlank()) {
                    drawParagraph("知识点 / 题型：${mistake.knowledgeTags}", mutedPaint, 7f)
                }
                drawParagraph(mistake.questionText.ifBlank { "（尚未录入完整题目，请在练习时补充）" }, bodyPaint, 14f)
                drawTextLine("作答区", labelPaint, 3f)
                repeat(9) { drawRule() }
                drawParagraph("完成后再查看文末参考解析。", mutedPaint, 4f)
            }

            nextPage()
            drawTextLine("参考解析", headingPaint, 5f)
            drawParagraph("建议先完成全部题目，再回看错因与正确思路。", mutedPaint, 12f)
            mistakes.forEachIndexed { index, mistake ->
                if (index > 0) nextPage()
                drawTextLine("第 ${index + 1} 题  ·  ${mistake.subject}", labelPaint, 4f)
                drawTextLine(mistake.title, headingPaint, 7f)
                if (mistake.myAnswer.isNotBlank()) {
                    drawTextLine("当时的答案 / 思路", labelPaint, 2f)
                    drawParagraph(mistake.myAnswer, bodyPaint, 8f)
                }
                if (mistake.correctAnswer.isNotBlank()) {
                    drawTextLine("参考答案", labelPaint, 2f)
                    drawParagraph(mistake.correctAnswer, bodyPaint, 8f)
                }
                drawTextLine("错因与正确思路", labelPaint, 2f)
                drawParagraph(mistake.analysis, bodyPaint, 10f)
            }
            finishPage()

            val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                ?: File(context.filesDir, "documents")
            if (!directory.exists() && !directory.mkdirs()) {
                throw IllegalStateException("无法创建 PDF 保存目录")
            }
            val filename = "NEXUS-mistake-review-${SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())}.pdf"
            val output = File(directory, filename)
            FileOutputStream(output).use { document.writeTo(it) }
            return output
        } finally {
            document.close()
        }
    }

    private fun textPaint(size: Float, color: Int, bold: Boolean = false) =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = if (bold) android.graphics.Typeface.create(
                android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD
            ) else android.graphics.Typeface.DEFAULT
        }

    companion object {
        private const val PAGE_WIDTH = 595
        private const val PAGE_HEIGHT = 842
        private const val MARGIN = 48f
        private const val CONTENT_BOTTOM = PAGE_HEIGHT - 54f
        private const val COLOR_INK = android.graphics.Color.rgb(28, 43, 60)
        private const val COLOR_MUTED = android.graphics.Color.rgb(100, 117, 135)
        private const val COLOR_ACCENT = android.graphics.Color.rgb(40, 115, 164)
        private const val COLOR_RULE = android.graphics.Color.rgb(190, 202, 214)
    }
}
