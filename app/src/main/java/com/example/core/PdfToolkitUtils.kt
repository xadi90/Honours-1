package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

data class PdfCompressionSummary(
    val outputFile: File,
    val pageCount: Int,
    val originalBytes: Long,
    val compressedBytes: Long
)

object PdfToolkitUtils {

    suspend fun getUriSizeAndPageCount(context: Context, uri: Uri): Pair<Long, Int> =
        withContext(Dispatchers.IO) {
            val temp = File(context.cacheDir, "inspect_${System.currentTimeMillis()}.pdf")
            try {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(temp).use { output -> input.copyTo(output) }
                } ?: return@withContext 0L to 0
                val count = PdfUtils.getPdfPageCount(temp)
                temp.length() to count
            } catch (_: Exception) {
                0L to 0
            } finally {
                temp.delete()
            }
        }

    suspend fun mergePdfUris(
        context: Context,
        uris: List<Uri>,
        outputName: String = "solucion_merged_${System.currentTimeMillis()}.pdf"
    ): Result<Pair<File, Int>> = withContext(Dispatchers.IO) {
        runCatching {
            require(uris.size >= 2) { "Select at least 2 PDFs to merge" }
            val document = PdfDocument()
            var outPageNumber = 1
            for ((index, uri) in uris.withIndex()) {
                val temp = File(context.cacheDir, "merge_in_${index}_${System.currentTimeMillis()}.pdf")
                var pfd: ParcelFileDescriptor? = null
                var renderer: PdfRenderer? = null
                try {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(temp).use { output -> input.copyTo(output) }
                    } ?: continue
                    pfd = ParcelFileDescriptor.open(temp, ParcelFileDescriptor.MODE_READ_ONLY)
                    renderer = PdfRenderer(pfd)
                    val pagesToCopy = renderer.pageCount.coerceAtMost(80)
                    for (p in 0 until pagesToCopy) {
                        val srcPage = renderer.openPage(p)
                        val w = (srcPage.width * 1.5f).toInt().coerceIn(400, 1800)
                        val h = (srcPage.height * 1.5f).toInt().coerceIn(500, 2600)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        srcPage.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        srcPage.close()

                        val pageInfo = PdfDocument.PageInfo.Builder(595, (595f * h / w).toInt().coerceIn(400, 1200), outPageNumber++).create()
                        val outPage = document.startPage(pageInfo)
                        val destRect = android.graphics.Rect(0, 0, pageInfo.pageWidth, pageInfo.pageHeight)
                        outPage.canvas.drawBitmap(bmp, null, destRect, null)
                        document.finishPage(outPage)
                        bmp.recycle()
                    }
                } finally {
                    try { renderer?.close() } catch (_: Exception) {}
                    try { pfd?.close() } catch (_: Exception) {}
                    temp.delete()
                }
            }
            require(outPageNumber > 1) { "Selected PDFs contained no readable pages" }
            val outFile = AppSecurityGuard.resolveConfinedFile(
                baseDir = PdfUtils.getExportDirectory(context),
                rawFileName = outputName,
                fallbackName = "merged_document.pdf"
            )
            FileOutputStream(outFile).use { document.writeTo(it) }
            document.close()
            outFile to (outPageNumber - 1)
        }
    }

    suspend fun splitPdfUri(
        context: Context,
        uri: Uri,
        startPage1Based: Int,
        endPage1Based: Int,
        outputName: String = "solucion_split_${System.currentTimeMillis()}.pdf"
    ): Result<Pair<File, Int>> = withContext(Dispatchers.IO) {
        runCatching {
            val temp = File(context.cacheDir, "split_in_${System.currentTimeMillis()}.pdf")
            var pfd: ParcelFileDescriptor? = null
            var renderer: PdfRenderer? = null
            try {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(temp).use { output -> input.copyTo(output) }
                } ?: error("Cannot read selected PDF")
                pfd = ParcelFileDescriptor.open(temp, ParcelFileDescriptor.MODE_READ_ONLY)
                renderer = PdfRenderer(pfd)
                val total = renderer.pageCount
                require(total > 0) { "Selected PDF has 0 pages" }
                val sIdx = (startPage1Based - 1).coerceIn(0, total - 1)
                val eIdx = (endPage1Based - 1).coerceIn(sIdx, total - 1)

                val document = PdfDocument()
                var outPageNum = 1
                for (i in sIdx..eIdx) {
                    val srcPage = renderer.openPage(i)
                    val w = (srcPage.width * 1.6f).toInt().coerceIn(400, 1800)
                    val h = (srcPage.height * 1.6f).toInt().coerceIn(500, 2600)
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(Color.WHITE)
                    srcPage.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    srcPage.close()

                    val pageInfo = PdfDocument.PageInfo.Builder(595, (595f * h / w).toInt().coerceIn(400, 1200), outPageNum++).create()
                    val outPage = document.startPage(pageInfo)
                    outPage.canvas.drawBitmap(bmp, null, android.graphics.Rect(0, 0, pageInfo.pageWidth, pageInfo.pageHeight), null)
                    document.finishPage(outPage)
                    bmp.recycle()
                }
                val outFile = AppSecurityGuard.resolveConfinedFile(
                    baseDir = PdfUtils.getExportDirectory(context),
                    rawFileName = outputName,
                    fallbackName = "split_document.pdf"
                )
                FileOutputStream(outFile).use { document.writeTo(it) }
                document.close()
                outFile to (outPageNum - 1)
            } finally {
                try { renderer?.close() } catch (_: Exception) {}
                try { pfd?.close() } catch (_: Exception) {}
                temp.delete()
            }
        }
    }

    suspend fun compressPdfUri(
        context: Context,
        uri: Uri,
        jpegQuality: Int = 55,
        renderScale: Float = 1.0f,
        outputName: String = "solucion_compressed_${System.currentTimeMillis()}.pdf"
    ): Result<PdfCompressionSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val temp = File(context.cacheDir, "comp_in_${System.currentTimeMillis()}.pdf")
            var pfd: ParcelFileDescriptor? = null
            var renderer: PdfRenderer? = null
            try {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(temp).use { output -> input.copyTo(output) }
                } ?: error("Cannot read selected PDF")
                val origBytes = temp.length()
                pfd = ParcelFileDescriptor.open(temp, ParcelFileDescriptor.MODE_READ_ONLY)
                renderer = PdfRenderer(pfd)
                val total = renderer.pageCount.coerceAtMost(80)
                require(total > 0) { "Selected PDF has 0 pages" }

                val document = PdfDocument()
                for (i in 0 until total) {
                    val srcPage = renderer.openPage(i)
                    val w = (srcPage.width * renderScale.coerceIn(0.6f, 1.5f)).toInt().coerceIn(320, 1240)
                    val h = (srcPage.height * renderScale.coerceIn(0.6f, 1.5f)).toInt().coerceIn(420, 1750)
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565)
                    bmp.eraseColor(Color.WHITE)
                    srcPage.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    srcPage.close()

                    val baos = ByteArrayOutputStream()
                    bmp.compress(Bitmap.CompressFormat.JPEG, jpegQuality.coerceIn(25, 92), baos)
                    bmp.recycle()
                    val compressedBmp = BitmapFactory.decodeByteArray(baos.toByteArray(), 0, baos.size())

                    val pageInfo = PdfDocument.PageInfo.Builder(595, (595f * h / w).toInt().coerceIn(400, 1200), i + 1).create()
                    val outPage = document.startPage(pageInfo)
                    if (compressedBmp != null) {
                        outPage.canvas.drawBitmap(compressedBmp, null, android.graphics.Rect(0, 0, pageInfo.pageWidth, pageInfo.pageHeight), null)
                        compressedBmp.recycle()
                    }
                    document.finishPage(outPage)
                }
                val outFile = AppSecurityGuard.resolveConfinedFile(
                    baseDir = PdfUtils.getExportDirectory(context),
                    rawFileName = outputName,
                    fallbackName = "compressed_document.pdf"
                )
                FileOutputStream(outFile).use { document.writeTo(it) }
                document.close()
                PdfCompressionSummary(outFile, total, origBytes, outFile.length())
            } finally {
                try { renderer?.close() } catch (_: Exception) {}
                try { pfd?.close() } catch (_: Exception) {}
                temp.delete()
            }
        }
    }

    suspend fun exportCleanDocumentPdf(
        context: Context,
        fileName: String,
        headerTitle: String,
        subHeader: String,
        bodyText: String
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val outFile = AppSecurityGuard.resolveConfinedFile(
                baseDir = PdfUtils.getExportDirectory(context),
                rawFileName = fileName,
                fallbackName = "solucion_doc_${System.currentTimeMillis()}.pdf"
            )
            val pageWidth = 595
            val pageHeight = 842
            val margin = 44f
            val contentWidth = (pageWidth - margin * 2).toInt()

            val headerBgPaint = Paint().apply { color = Color.rgb(36, 87, 214) }
            val headerPaint = TextPaint().apply {
                color = Color.WHITE
                textSize = 15f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val subPaint = TextPaint().apply {
                color = Color.rgb(225, 236, 255)
                textSize = 10.5f
                isAntiAlias = true
            }
            val bodyPaint = TextPaint().apply {
                color = Color.rgb(23, 27, 38)
                textSize = 11f
                isAntiAlias = true
            }
            val rulePaint = Paint().apply {
                color = Color.rgb(220, 226, 238)
                strokeWidth = 1f
            }
            val footerPaint = TextPaint().apply {
                color = Color.rgb(115, 123, 140)
                textSize = 9f
                isAntiAlias = true
            }

            val document = PdfDocument()
            val layout = StaticLayout.Builder
                .obtain(bodyText, 0, bodyText.length, bodyPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(4f, 1.15f)
                .build()

            var line = 0
            var pageNo = 1
            while (line < layout.lineCount || pageNo == 1) {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNo).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas
                val topOffset = if (pageNo == 1) {
                    canvas.drawRect(0f, 0f, pageWidth.toFloat(), 80f, headerBgPaint)
                    canvas.drawText(headerTitle.take(64), margin, 36f, headerPaint)
                    canvas.drawText(subHeader.take(80), margin, 58f, subPaint)
                    104f
                } else 48f

                var y = topOffset
                val limit = pageHeight - 48f
                while (line < layout.lineCount) {
                    val lh = (layout.getLineBottom(line) - layout.getLineTop(line)).toFloat()
                    if (y + lh > limit) break
                    val str = bodyText.substring(layout.getLineStart(line), layout.getLineEnd(line)).trimEnd('\n', '\r')
                    canvas.drawText(str, margin, y - layout.getLineAscent(line), bodyPaint)
                    y += lh
                    line++
                }
                canvas.drawLine(margin, pageHeight - 34f, pageWidth - margin, pageHeight - 34f, rulePaint)
                canvas.drawText("Generated by Solución • Page $pageNo", margin, pageHeight - 20f, footerPaint)
                document.finishPage(page)
                pageNo++
                if (line >= layout.lineCount) break
            }
            FileOutputStream(outFile).use { document.writeTo(it) }
            document.close()
            outFile
        }
    }

    suspend fun bitmapsToPdf(
        context: Context,
        bitmaps: List<Bitmap>,
        highContrastScan: Boolean,
        fileName: String = "solucion_scan_${System.currentTimeMillis()}.pdf"
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            require(bitmaps.isNotEmpty()) { "Add at least one captured or picked page" }
            val outFile = AppSecurityGuard.resolveConfinedFile(
                baseDir = PdfUtils.getExportDirectory(context),
                rawFileName = fileName,
                fallbackName = "scanned_document.pdf"
            )
            val document = PdfDocument()
            bitmaps.forEachIndexed { idx, src ->
                val processed = if (highContrastScan) applyScanEnhancement(src, grayscale = true, contrast = 1.45f, brightness = 12f) else src
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, idx + 1).create()
                val page = document.startPage(pageInfo)
                page.canvas.drawColor(Color.WHITE)
                val pad = 24f
                val availW = 595f - pad * 2
                val availH = 842f - pad * 2
                val scale = minOf(availW / processed.width, availH / processed.height)
                val dw = processed.width * scale
                val dh = processed.height * scale
                val left = (595f - dw) / 2f
                val top = (842f - dh) / 2f
                page.canvas.drawBitmap(processed, null, android.graphics.RectF(left, top, left + dw, top + dh), null)
                document.finishPage(page)
                if (processed !== src) processed.recycle()
            }
            FileOutputStream(outFile).use { document.writeTo(it) }
            document.close()
            outFile
        }
    }

    fun applyScanEnhancement(
        src: Bitmap,
        grayscale: Boolean = false,
        contrast: Float = 1.0f,
        brightness: Float = 0f,
        rotateDegrees: Float = 0f
    ): Bitmap {
        val rotated = if (rotateDegrees % 360f != 0f) {
            val mat = Matrix().apply { postRotate(rotateDegrees) }
            Bitmap.createBitmap(src, 0, 0, src.width, src.height, mat, true)
        } else src

        val out = Bitmap.createBitmap(rotated.width, rotated.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val cm = ColorMatrix()
        if (grayscale) {
            val sat = ColorMatrix().apply { setSaturation(0f) }
            cm.postConcat(sat)
        }
        val t = (1f - contrast) * 128f + brightness
        val cMat = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, t,
                0f, contrast, 0f, 0f, t,
                0f, 0f, contrast, 0f, t,
                0f, 0f, 0f, 1f, 0f
            )
        )
        cm.postConcat(cMat)
        paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(rotated, 0f, 0f, paint)
        if (rotated !== src) rotated.recycle()
        return out
    }

    suspend fun saveBitmapAndGetShareUri(
        context: Context,
        bitmap: Bitmap,
        fileName: String,
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.PNG,
        quality: Int = 95
    ): Result<Pair<File, Uri>> = withContext(Dispatchers.IO) {
        runCatching {
            val outFile = AppSecurityGuard.resolveConfinedFile(
                baseDir = PdfUtils.getExportDirectory(context),
                rawFileName = fileName,
                fallbackName = "solucion_export_${System.currentTimeMillis()}.png"
            )
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(format, quality.coerceIn(10, 100), fos)
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            outFile to uri
        }
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = PdfUtils.getShareUri(context, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }
}
