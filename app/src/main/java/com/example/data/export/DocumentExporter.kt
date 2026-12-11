package com.example.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.local.StoryProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

enum class ExportFormat(
    val label: String,
    val extension: String,
    val mimeType: String,
    val subtitle: String
) {
    PDF("Documento PDF", "pdf", "application/pdf", "Libro maquetado o guion paginado"),
    DOCX("Microsoft Word (.docx)", "docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "Compatible con Word, Docs y LibreOffice"),
    FOUNTAIN("Guion Fountain (.fountain)", "fountain", "text/plain", "Estándar plano para cine y teatro"),
    TXT("Texto Plano (.txt)", "txt", "text/plain", "Prosa limpia UTF-8 sin formato")
}

object DocumentExporter {

    suspend fun exportToStream(
        project: StoryProject,
        format: ExportFormat,
        isScreenplayContent: Boolean,
        outputStream: OutputStream
    ) = withContext(Dispatchers.IO) {
        when (format) {
            ExportFormat.PDF -> writePdf(project, isScreenplayContent, outputStream)
            ExportFormat.DOCX -> writeDocx(project, isScreenplayContent, outputStream)
            ExportFormat.FOUNTAIN -> {
                val content = buildFountainContent(project)
                outputStream.write(content.toByteArray(Charsets.UTF_8))
            }
            ExportFormat.TXT -> {
                val content = buildTxtContent(project, isScreenplayContent)
                outputStream.write(content.toByteArray(Charsets.UTF_8))
            }
        }
    }

    suspend fun createShareIntent(
        context: Context,
        project: StoryProject,
        format: ExportFormat,
        isScreenplayContent: Boolean
    ): Intent = withContext(Dispatchers.IO) {
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val baseName = project.title.ifBlank { "StoryCraft_Borrador" }
            .replace(Regex("[^A-Za-z0-9_\\-]"), "_")
            .take(40)
        val file = File(exportsDir, "$baseName.${format.extension}")
        file.outputStream().use { out ->
            exportToStream(project, format, isScreenplayContent, out)
        }
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        Intent(Intent.ACTION_SEND).apply {
            type = format.mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, project.title.ifBlank { "Historia StoryCraft" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun suggestedFileName(project: StoryProject, format: ExportFormat): String {
        val base = project.title.ifBlank { "StoryCraft_Historia" }
            .replace(Regex("[^A-Za-z0-9ÁÉÍÓÚáéíóúÑñ_\\-\\s]"), "")
            .trim()
            .replace(" ", "_")
            .take(40)
        return "$base.${format.extension}"
    }

    private fun buildTxtContent(project: StoryProject, isScreenplayContent: Boolean): String {
        if (isScreenplayContent && project.fountainScript.isNotBlank()) {
            return project.fountainScript
        }
        return buildString {
            appendLine(project.title.ifBlank { "Sin título" })
            appendLine(project.dateText)
            appendLine("=".repeat(32))
            appendLine()
            appendLine(project.fullProse())
        }
    }

    private fun buildFountainContent(project: StoryProject): String {
        if (project.fountainScript.isNotBlank()) return project.fountainScript
        val title = project.title.ifBlank { "SIN TÍTULO" }.uppercase()
        return buildString {
            appendLine("Title: $title")
            appendLine("Draft date: ${project.dateText}")
            appendLine()
            appendLine("INT. ESCENA - DÍA")
            appendLine()
            appendLine(project.fullProse())
        }
    }

    private fun writePdf(
        project: StoryProject,
        isScreenplayContent: Boolean,
        outputStream: OutputStream
    ) {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 56
        val contentWidth = pageWidth - margin * 2

        val pdf = PdfDocument()
        val bodyText = if (isScreenplayContent && project.fountainScript.isNotBlank()) {
            project.fountainScript
        } else {
            project.fullProse().ifBlank { "(Hoja vacía)" }
        }

        val titlePaint = Paint().apply {
            color = Color.rgb(44, 35, 29)
            textSize = if (isScreenplayContent) 16f else 20f
            typeface = if (isScreenplayContent) Typeface.MONOSPACE else Typeface.SERIF
            isFakeBoldText = true
            isAntiAlias = true
        }
        val datePaint = Paint().apply {
            color = Color.rgb(110, 95, 85)
            textSize = 10f
            typeface = if (isScreenplayContent) Typeface.MONOSPACE else Typeface.SERIF
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }
        val textPaint = TextPaint().apply {
            color = Color.rgb(35, 30, 26)
            textSize = if (isScreenplayContent) 11f else 12.5f
            typeface = if (isScreenplayContent) Typeface.MONOSPACE else Typeface.SERIF
            isAntiAlias = true
        }

        val layout = StaticLayout.Builder
            .obtain(bodyText, 0, bodyText.length, textPaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(4f, 1.25f)
            .build()

        var pageNumber = 1
        var lineIndex = 0
        val totalLines = layout.lineCount

        while (lineIndex < totalLines || pageNumber == 1) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            canvas.drawColor(Color.rgb(252, 249, 242))

            var yCursor = margin.toFloat()
            if (pageNumber == 1) {
                canvas.drawText(project.dateText, (pageWidth - margin).toFloat(), yCursor, datePaint)
                yCursor += 26f
                canvas.drawText(
                    project.title.ifBlank { "Sin título" },
                    margin.toFloat(),
                    yCursor,
                    titlePaint
                )
                yCursor += 30f
            } else {
                canvas.drawText("— $pageNumber —", (pageWidth - margin).toFloat(), yCursor, datePaint)
                yCursor += 24f
            }

            val maxY = pageHeight - margin
            while (lineIndex < totalLines) {
                val lineHeight = layout.getLineBottom(lineIndex) - layout.getLineTop(lineIndex)
                if (yCursor + lineHeight > maxY) break
                val start = layout.getLineStart(lineIndex)
                val end = layout.getLineEnd(lineIndex)
                val lineStr = bodyText.substring(start, end).trimEnd('\n', '\r')
                canvas.drawText(lineStr, margin.toFloat(), yCursor - layout.getLineAscent(lineIndex), textPaint)
                yCursor += lineHeight
                lineIndex++
            }

            pdf.finishPage(page)
            pageNumber++
            if (lineIndex >= totalLines) break
        }

        pdf.writeTo(outputStream)
        pdf.close()
    }

    private fun writeDocx(
        project: StoryProject,
        isScreenplayContent: Boolean,
        outputStream: OutputStream
    ) {
        val title = escapeXml(project.title.ifBlank { "Sin título" })
        val date = escapeXml(project.dateText)
        val rawBody = if (isScreenplayContent && project.fountainScript.isNotBlank()) {
            project.fountainScript
        } else {
            project.fullProse()
        }
        val paragraphsXml = rawBody.split("\n").joinToString("") { line ->
            val fontTag = if (isScreenplayContent) """<w:rFonts w:ascii="Courier New" w:hAnsi="Courier New"/>""" else ""
            """<w:p><w:r><w:rPr>$fontTag</w:rPr><w:t xml:space="preserve">${escapeXml(line)}</w:t></w:r></w:p>"""
        }

        val documentXml = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
              <w:body>
                <w:p><w:pPr><w:jc w:val="right"/></w:pPr><w:r><w:t>$date</w:t></w:r></w:p>
                <w:p><w:r><w:rPr><w:b/><w:sz w:val="36"/></w:rPr><w:t>$title</w:t></w:r></w:p>
                <w:p/>
                $paragraphsXml
                <w:sectPr><w:pgSz w:w="11906" w:h="16838"/></w:sectPr>
              </w:body>
            </w:document>
        """.trimIndent()

        val contentTypes = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
              <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
              <Default Extension="xml" ContentType="application/xml"/>
              <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
            </Types>
        """.trimIndent()

        val rels = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
              <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
            </Relationships>
        """.trimIndent()

        val buffer = ByteArrayOutputStream()
        ZipOutputStream(buffer).use { zip ->
            zip.putNextEntry(ZipEntry("[Content_Types].xml"))
            zip.write(contentTypes.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("_rels/.rels"))
            zip.write(rels.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("word/document.xml"))
            zip.write(documentXml.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        outputStream.write(buffer.toByteArray())
    }

    private fun escapeXml(input: String): String = input
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")
}
