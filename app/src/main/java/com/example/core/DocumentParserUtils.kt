package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.io.StringReader
import java.util.zip.ZipInputStream

data class ParsedDocumentAttachment(
    val fileName: String,
    val mimeType: String,
    val extension: String,
    val extractedText: String,
    val pageBitmaps: List<Bitmap> = emptyList(),
    val summaryLabel: String
)

object DocumentParserUtils {

    private const val MAX_TEXT_CHARS = 18_000
    private const val MAX_FILE_BYTES = 12 * 1024 * 1024

    suspend fun parseDocumentUri(context: Context, uri: Uri): Result<ParsedDocumentAttachment> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val mimeType = resolver.getType(uri).orEmpty()
                val fileName = resolveFileName(context, uri)
                val ext = fileName.substringAfterLast('.', "").lowercase()

                when {
                    ext == "pdf" || mimeType.contains("pdf", ignoreCase = true) -> {
                        val bitmaps = PdfUtils.extractPdfPagesAsBitmaps(context, uri, maxPages = 3)
                        val bytes = resolver.openInputStream(uri)?.use { readBoundedBytes(it) } ?: ByteArray(0)
                        val pdfText = extractBasicPdfText(bytes)
                        val summary = buildString {
                            append("PDF: $fileName")
                            if (bitmaps.isNotEmpty()) append(" (${bitmaps.size} pages rendered)")
                        }
                        ParsedDocumentAttachment(
                            fileName = fileName,
                            mimeType = mimeType.ifBlank { "application/pdf" },
                            extension = "pdf",
                            extractedText = pdfText,
                            pageBitmaps = bitmaps,
                            summaryLabel = summary
                        )
                    }

                    ext == "docx" || mimeType.contains("wordprocessingml", ignoreCase = true) -> {
                        val text = resolver.openInputStream(uri)?.use { parseDocxText(it) }.orEmpty()
                        require(text.isNotBlank()) { "Could not extract readable text from $fileName." }
                        ParsedDocumentAttachment(
                            fileName = fileName,
                            mimeType = mimeType.ifBlank { "application/vnd.openxmlformats-officedocument.wordprocessingml.document" },
                            extension = "docx",
                            extractedText = text.take(MAX_TEXT_CHARS),
                            summaryLabel = "DOCX • ${text.length.coerceAtMost(MAX_TEXT_CHARS)} chars"
                        )
                    }

                    ext == "xlsx" || mimeType.contains("spreadsheetml", ignoreCase = true) -> {
                        val text = resolver.openInputStream(uri)?.use { parseXlsxText(it) }.orEmpty()
                        require(text.isNotBlank()) { "Could not extract spreadsheet cells from $fileName." }
                        ParsedDocumentAttachment(
                            fileName = fileName,
                            mimeType = mimeType.ifBlank { "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" },
                            extension = "xlsx",
                            extractedText = text.take(MAX_TEXT_CHARS),
                            summaryLabel = "XLSX • ${text.length.coerceAtMost(MAX_TEXT_CHARS)} chars"
                        )
                    }

                    ext == "pptx" || mimeType.contains("presentationml", ignoreCase = true) -> {
                        val text = resolver.openInputStream(uri)?.use { parsePptxText(it) }.orEmpty()
                        require(text.isNotBlank()) { "Could not extract slide text from $fileName." }
                        ParsedDocumentAttachment(
                            fileName = fileName,
                            mimeType = mimeType.ifBlank { "application/vnd.openxmlformats-officedocument.presentationml.presentation" },
                            extension = "pptx",
                            extractedText = text.take(MAX_TEXT_CHARS),
                            summaryLabel = "PPTX • ${text.length.coerceAtMost(MAX_TEXT_CHARS)} chars"
                        )
                    }

                    ext in setOf("txt", "md", "csv", "json", "xml", "log", "kt", "py", "js", "html") ||
                        mimeType.startsWith("text/") -> {
                        val bytes = resolver.openInputStream(uri)?.use { readBoundedBytes(it) } ?: ByteArray(0)
                        val text = bytes.toString(Charsets.UTF_8).trim()
                        require(text.isNotBlank()) { "Selected file $fileName is empty." }
                        ParsedDocumentAttachment(
                            fileName = fileName,
                            mimeType = mimeType.ifBlank { "text/plain" },
                            extension = ext.ifBlank { "txt" },
                            extractedText = text.take(MAX_TEXT_CHARS),
                            summaryLabel = "${ext.uppercase().ifBlank { "TXT" }} • ${text.length.coerceAtMost(MAX_TEXT_CHARS)} chars"
                        )
                    }

                    else -> {
                        throw IllegalArgumentException("Unsupported file format ($fileName). Supported: PDF, DOCX, XLSX, PPTX, TXT, CSV, JSON, MD.")
                    }
                }
            }
        }

    fun parseDocxText(input: InputStream): String {
        val zipBytes = readBoundedBytes(input)
        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (entry.name == "word/document.xml") {
                    val xml = zis.readBytes().toString(Charsets.UTF_8)
                    return extractWordXmlParagraphs(xml)
                }
                entry = zis.nextEntry
            }
        }
        return ""
    }

    fun parseXlsxText(input: InputStream): String {
        val zipBytes = readBoundedBytes(input)
        val sharedStrings = mutableListOf<String>()
        val sheets = sortedMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                when {
                    entry.name == "xl/sharedStrings.xml" -> {
                        val xml = zis.readBytes().toString(Charsets.UTF_8)
                        sharedStrings.addAll(extractSharedStringsXml(xml))
                    }
                    entry.name.startsWith("xl/worksheets/sheet") && entry.name.endsWith(".xml") -> {
                        sheets[entry.name] = zis.readBytes().toString(Charsets.UTF_8)
                    }
                }
                entry = zis.nextEntry
            }
        }
        return buildString {
            sheets.entries.forEachIndexed { idx, (name, xml) ->
                if (idx > 0) appendLine()
                appendLine("=== Sheet ${idx + 1} (${name.substringAfterLast('/')}) ===")
                appendLine(extractSheetRows(xml, sharedStrings))
            }
        }.trim()
    }

    fun parsePptxText(input: InputStream): String {
        val zipBytes = readBoundedBytes(input)
        val slides = mutableListOf<Pair<Int, String>>()
        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (entry.name.startsWith("ppt/slides/slide") && entry.name.endsWith(".xml")) {
                    val slideNum = entry.name
                        .substringAfter("slide")
                        .substringBefore(".xml")
                        .toIntOrNull() ?: 999
                    val xml = zis.readBytes().toString(Charsets.UTF_8)
                    val text = extractXmlTextByTag(xml, "t")
                    if (text.isNotBlank()) {
                        slides.add(slideNum to text)
                    }
                }
                entry = zis.nextEntry
            }
        }
        return slides.sortedBy { it.first }
            .joinToString("\n\n") { (num, text) -> "--- Slide $num ---\n$text" }
            .trim()
    }

    internal fun extractWordXmlParagraphs(xml: String): String {
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = true }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))
        val out = StringBuilder()
        val currentParagraph = StringBuilder()
        var inTextTag = false
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "t" -> inTextTag = true
                        "tab" -> currentParagraph.append('\t')
                        "br" -> currentParagraph.append('\n')
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inTextTag) {
                        currentParagraph.append(parser.text)
                    }
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name) {
                        "t" -> inTextTag = false
                        "p" -> {
                            val line = currentParagraph.toString().trim()
                            if (line.isNotEmpty()) {
                                out.appendLine(line)
                            }
                            currentParagraph.clear()
                        }
                    }
                }
            }
            event = parser.next()
        }
        return out.toString().trim()
    }

    private fun extractSharedStringsXml(xml: String): List<String> {
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = true }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))
        val list = mutableListOf<String>()
        val itemText = StringBuilder()
        var inSi = false
        var inT = false
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    if (parser.name == "si") {
                        inSi = true
                        itemText.clear()
                    } else if (inSi && parser.name == "t") {
                        inT = true
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inT) itemText.append(parser.text)
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "t") inT = false
                    else if (parser.name == "si") {
                        list.add(itemText.toString())
                        inSi = false
                    }
                }
            }
            event = parser.next()
        }
        return list
    }

    private fun extractSheetRows(xml: String, sharedStrings: List<String>): String {
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = true }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))
        val out = StringBuilder()
        val rowCells = mutableListOf<String>()
        var cellType = ""
        var inValue = false
        var inInlineT = false
        val valueBuf = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "row" -> rowCells.clear()
                        "c" -> {
                            cellType = parser.getAttributeValue(null, "t").orEmpty()
                            valueBuf.clear()
                        }
                        "v" -> {
                            inValue = true
                            valueBuf.clear()
                        }
                        "t" -> inInlineT = true
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inValue || inInlineT) valueBuf.append(parser.text)
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name) {
                        "v" -> inValue = false
                        "t" -> inInlineT = false
                        "c" -> {
                            val raw = valueBuf.toString().trim()
                            val resolved = if (cellType == "s") {
                                raw.toIntOrNull()?.let { sharedStrings.getOrNull(it) } ?: raw
                            } else {
                                raw
                            }
                            if (resolved.isNotEmpty()) rowCells.add(resolved)
                        }
                        "row" -> {
                            if (rowCells.isNotEmpty()) {
                                out.appendLine(rowCells.joinToString(" | "))
                            }
                        }
                    }
                }
            }
            event = parser.next()
        }
        return out.toString().trim()
    }

    private fun extractXmlTextByTag(xml: String, targetTag: String): String {
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = true }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))
        val out = StringBuilder()
        var inTag = false
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> if (parser.name == targetTag) inTag = true
                XmlPullParser.TEXT -> if (inTag) out.append(parser.text)
                XmlPullParser.END_TAG -> if (parser.name == targetTag) {
                    inTag = false
                    out.append('\n')
                }
            }
            event = parser.next()
        }
        return out.lines().map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n")
    }

    private fun extractBasicPdfText(bytes: ByteArray): String {
        if (bytes.isEmpty()) return ""
        val raw = bytes.toString(Charsets.ISO_8859_1)
        val matches = Regex("\\(([^()]{3,180})\\)\\s*Tj").findAll(raw)
        val joined = matches.map { it.groupValues[1] }
            .filter { token -> token.any { it.isLetterOrDigit() } }
            .take(250)
            .joinToString(" ")
            .replace("\\n", "\n")
            .trim()
        return joined.take(4500)
    }

    private fun readBoundedBytes(input: InputStream): ByteArray {
        val buffer = ByteArray(8192)
        val out = java.io.ByteArrayOutputStream()
        var total = 0
        while (total < MAX_FILE_BYTES) {
            val read = input.read(buffer)
            if (read <= 0) break
            out.write(buffer, 0, read)
            total += read
        }
        return out.toByteArray()
    }

    private fun resolveFileName(context: Context, uri: Uri): String {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "document"
    }
}
