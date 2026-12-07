package com.example.ui.screens.superhub

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.PdfToolkitUtils
import com.example.core.PdfUtils
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.MinimalSurfaceCard
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BusinessAndCreativeWorkspace(targetKey: String) {
    when (targetKey) {
        "invoice_builder" -> InvoiceBuilderWorkspace()
        "pro_doc_builder" -> ProDocumentCreatorWorkspace()
        "cv_resume_builder" -> CvResumeBuilderWorkspace()
        "image_studio_editor" -> ImageStudioEditorWorkspace()
        "poster_studio" -> PosterDesignerStudioWorkspace()
        "mind_map_canvas" -> MindMapCanvasWorkspace()
    }
}

private data class InvoiceLine(val description: String, val qty: Double, val unitPrice: Double)

@Composable
private fun InvoiceBuilderWorkspace() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var businessName by remember { mutableStateOf("Solución Consulting") }
    var clientName by remember { mutableStateOf("Acme Tech Ltd.") }
    var currency by remember { mutableStateOf("$") }
    var taxPctStr by remember { mutableStateOf("5") }
    var itemDesc by remember { mutableStateOf("") }
    var itemQty by remember { mutableStateOf("1") }
    var itemPrice by remember { mutableStateOf("250") }
    val lines = remember { mutableStateListOf(InvoiceLine("AI Strategy Workshop", 1.0, 450.0)) }

    val subtotal = lines.sumOf { it.qty * it.unitPrice }
    val taxAmt = subtotal * ((taxPctStr.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 50.0) / 100.0)
    val grandTotal = subtotal + taxAmt

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = businessName, onValueChange = { businessName = it }, label = { Text("From / Business Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = clientName, onValueChange = { clientName = it }, label = { Text("Bill To / Client") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                        items(listOf("$", "৳", "€", "£")) { c -> FilterChip(selected = currency == c, onClick = { currency = c }, label = { Text(c) }) }
                    }
                    OutlinedTextField(value = taxPctStr, onValueChange = { taxPctStr = it }, label = { Text("Tax %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(0.6f))
                }
            }
        }
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add Line Item", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = itemDesc, onValueChange = { itemDesc = it }, label = { Text("Description") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = itemQty, onValueChange = { itemQty = it }, label = { Text("Qty") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(0.7f))
                    OutlinedTextField(value = itemPrice, onValueChange = { itemPrice = it }, label = { Text("Unit Price") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedButton(onClick = {
                    val q = itemQty.toDoubleOrNull() ?: 1.0
                    val p = itemPrice.toDoubleOrNull() ?: 0.0
                    if (itemDesc.isNotBlank() && p >= 0) {
                        lines.add(InvoiceLine(itemDesc.trim(), q, p))
                        itemDesc = ""
                    }
                }, enabled = itemDesc.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text("Add Line")
                }
                lines.forEachIndexed { idx, l ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${l.description} (${l.qty.toInt()} × $currency${String.format(Locale.US, "%.2f", l.unitPrice)})", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { lines.removeAt(idx) }) { Icon(Icons.Default.Delete, contentDescription = "Remove line", tint = MaterialTheme.colorScheme.error) }
                    }
                }
                Text(String.format(Locale.US, "Total: %s%.2f (Subtotal %s%.2f + Tax %s%.2f)", currency, grandTotal, currency, subtotal, currency, taxAmt), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Button(
                    onClick = {
                        val body = buildString {
                            appendLine("INVOICE")
                            appendLine("From: $businessName")
                            appendLine("Bill To: $clientName")
                            appendLine("----------------------------------------")
                            lines.forEachIndexed { i, l ->
                                appendLine("${i + 1}. ${l.description} | Qty ${l.qty} × $currency${l.unitPrice} = $currency${String.format(Locale.US, "%.2f", l.qty * l.unitPrice)}")
                            }
                            appendLine("----------------------------------------")
                            appendLine(String.format(Locale.US, "Subtotal: %s%.2f", currency, subtotal))
                            appendLine(String.format(Locale.US, "Tax (%s%%): %s%.2f", taxPctStr, currency, taxAmt))
                            appendLine(String.format(Locale.US, "GRAND TOTAL: %s%.2f", currency, grandTotal))
                        }
                        scope.launch {
                            PdfToolkitUtils.exportCleanDocumentPdf(context, "invoice_${System.currentTimeMillis()}.pdf", "$businessName — Invoice", "Client: $clientName", body)
                                .onSuccess { PdfToolkitUtils.shareFile(context, it, "application/pdf", "Share Invoice PDF") }
                                .onFailure { Toast.makeText(context, it.localizedMessage ?: "Invoice export failed", Toast.LENGTH_SHORT).show() }
                        }
                    },
                    enabled = lines.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("Export & Share Invoice PDF")
                }
            }
        }
    }
}

@Composable
private fun ProDocumentCreatorWorkspace() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val templates = mapOf(
        "SOP" to ("Standard Operating Procedure" to "1. Purpose\nDefine consistent execution criteria.\n\n2. Scope\nApplies to all project stakeholders.\n\n3. Procedure Steps\n- Step 1: Prepare checklist.\n- Step 2: Review & approve."),
        "Memo" to ("Executive Memo" to "TO: All Team Leads\nFROM: Operations\nSUBJECT: Quarterly Planning\n\nKey Action Items:\n1. Finalize OKRs by Friday.\n2. Share resource estimates."),
        "Report" to ("Research Summary Report" to "Executive Summary:\nCore findings highlight strong efficiency gains.\n\nMethodology:\nQuantitative benchmarking across 3 cohorts.\n\nRecommendations:\nPrioritize automation & onboarding clarity.")
    )
    var selected by remember { mutableStateOf("SOP") }
    var docTitle by remember { mutableStateOf(templates["SOP"]!!.first) }
    var body by remember { mutableStateOf(templates["SOP"]!!.second) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(templates.keys.toList()) { k ->
                FilterChip(selected = selected == k, onClick = {
                    selected = k
                    docTitle = templates[k]!!.first
                    body = templates[k]!!.second
                }, label = { Text(k) })
            }
        }
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = docTitle, onValueChange = { docTitle = it }, label = { Text("Document Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Document Content") }, minLines = 7, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    scope.launch {
                        PdfToolkitUtils.exportCleanDocumentPdf(context, "doc_${System.currentTimeMillis()}.pdf", docTitle.ifBlank { "Document" }, "Solución Professional Suite", body)
                            .onSuccess { PdfToolkitUtils.shareFile(context, it, "application/pdf", "Share PDF Document") }
                            .onFailure { Toast.makeText(context, it.localizedMessage ?: "Export failed", Toast.LENGTH_SHORT).show() }
                    }
                }, enabled = body.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Export & Share Formatted PDF") }
            }
        }
    }
}

@Composable
private fun CvResumeBuilderWorkspace() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var fullName by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Software Engineer / Analyst") }
    var contact by remember { mutableStateOf("email@example.com | +880-1XXX-XXXXXX | Dhaka") }
    var summary by remember { mutableStateOf("Results-driven professional focused on delivering scalable products and measurable impact.") }
    var experience by remember { mutableStateOf("• Led cross-functional feature launch (+35% engagement)\n• Automated reporting workflows saving 6h/week") }
    var skills by remember { mutableStateOf("Kotlin, Python, SQL, Product Strategy, Data Analysis") }
    var education by remember { mutableStateOf("B.Sc. / B.S.S. Honors — National University") }

    MinimalSurfaceCard {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MinimalBadgeChip(text = "ATS-Friendly Resume Builder")
            OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Target Role / Headline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Email | Phone | Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Professional Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = experience, onValueChange = { experience = it }, label = { Text("Experience & Impact") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text("Core Skills") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = education, onValueChange = { education = it }, label = { Text("Education") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    val cvBody = buildString {
                        appendLine(fullName.ifBlank { "Candidate Name" }.uppercase())
                        appendLine(role)
                        appendLine(contact)
                        appendLine("----------------------------------------")
                        appendLine("SUMMARY")
                        appendLine(summary)
                        appendLine()
                        appendLine("EXPERIENCE")
                        appendLine(experience)
                        appendLine()
                        appendLine("CORE SKILLS")
                        appendLine(skills)
                        appendLine()
                        appendLine("EDUCATION")
                        appendLine(education)
                    }
                    scope.launch {
                        PdfToolkitUtils.exportCleanDocumentPdf(context, "cv_${System.currentTimeMillis()}.pdf", fullName.ifBlank { "Resume" }, role, cvBody)
                            .onSuccess { PdfToolkitUtils.shareFile(context, it, "application/pdf", "Share Resume PDF") }
                            .onFailure { Toast.makeText(context, it.localizedMessage ?: "CV export failed", Toast.LENGTH_SHORT).show() }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Generate & Share PDF Resume")
            }
        }
    }
}

@Composable
private fun ImageStudioEditorWorkspace() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var rawBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var grayscale by remember { mutableStateOf(false) }
    var contrast by remember { mutableFloatStateOf(1.0f) }
    var brightness by remember { mutableFloatStateOf(0f) }
    var rotation by remember { mutableFloatStateOf(0f) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { rawBitmap = PdfUtils.decodeScaledBitmap(context, uri, 1280) }
    }
    val editedBitmap = remember(rawBitmap, grayscale, contrast, brightness, rotation) {
        rawBitmap?.let { PdfToolkitUtils.applyScanEnhancement(it, grayscale, contrast, brightness, rotation) }
    }

    MinimalSurfaceCard {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(if (rawBitmap == null) "Pick Photo to Edit" else "Change Photo")
            }
            editedBitmap?.let { bmp ->
                Image(bitmap = bmp.asImageBitmap(), contentDescription = "Edited photo preview", modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Fit)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Crisp Grayscale / Cutout Prep", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = grayscale, onCheckedChange = { grayscale = it })
                }
                Text("Contrast: ${String.format(Locale.US, "%.2f", contrast)}", style = MaterialTheme.typography.labelSmall)
                Slider(value = contrast, onValueChange = { contrast = it }, valueRange = 0.6f..1.8f)
                Text("Brightness: ${brightness.toInt()}", style = MaterialTheme.typography.labelSmall)
                Slider(value = brightness, onValueChange = { brightness = it }, valueRange = -60f..60f)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { rotation = (rotation + 90f) % 360f }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.RotateRight, contentDescription = null)
                        Spacer(Modifier.size(6.dp))
                        Text("Rotate 90°")
                    }
                    Button(onClick = {
                        scope.launch {
                            PdfToolkitUtils.saveBitmapAndGetShareUri(context, bmp, "edited_${System.currentTimeMillis()}.png")
                                .onSuccess { (file, _) -> PdfToolkitUtils.shareFile(context, file, "image/png", "Share Edited Image") }
                        }
                    }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(Modifier.size(6.dp))
                        Text("Export PNG")
                    }
                }
            }
        }
    }
}

@Composable
private fun PosterDesignerStudioWorkspace() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var badge by remember { mutableStateOf("SOLUCIÓN EVENT") }
    var headline by remember { mutableStateOf("Design The Future") }
    var subtitle by remember { mutableStateOf("Practical AI workflows for builders & teams") }
    var cta by remember { mutableStateOf("Join Live • Friday 8 PM") }

    val primaryArgb = MaterialTheme.colorScheme.primary.toArgb()
    val secondaryContainerArgb = MaterialTheme.colorScheme.primaryContainer.toArgb()
    val textArgb = MaterialTheme.colorScheme.onPrimary.toArgb()

    val posterBmp = remember(badge, headline, subtitle, cta, primaryArgb, secondaryContainerArgb, textArgb) {
        Bitmap.createBitmap(800, 1000, Bitmap.Config.ARGB_8888).apply {
            val canvas = Canvas(this)
            canvas.drawColor(primaryArgb)
            val accentPaint = Paint().apply { color = secondaryContainerArgb; alpha = 60 }
            canvas.drawCircle(680f, 160f, 180f, accentPaint)
            canvas.drawCircle(120f, 880f, 140f, accentPaint)

            val badgePaint = TextPaint().apply { color = secondaryContainerArgb; textSize = 30f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true }
            val titlePaint = TextPaint().apply { color = textArgb; textSize = 74f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true }
            val subPaint = TextPaint().apply { color = textArgb; alpha = 225; textSize = 36f; isAntiAlias = true }

            canvas.drawText(badge.uppercase().take(28), 64f, 140f, badgePaint)
            val titleLayout = StaticLayout.Builder.obtain(headline, 0, headline.length, titlePaint, 670).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
            canvas.save(); canvas.translate(64f, 240f); titleLayout.draw(canvas); canvas.restore()

            val subLayout = StaticLayout.Builder.obtain(subtitle, 0, subtitle.length, subPaint, 670).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
            canvas.save(); canvas.translate(64f, 520f); subLayout.draw(canvas); canvas.restore()

            canvas.drawText(cta.take(40), 64f, 880f, badgePaint)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(bitmap = posterBmp.asImageBitmap(), contentDescription = "Poster live preview", modifier = Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Fit)
                OutlinedTextField(value = badge, onValueChange = { badge = it }, label = { Text("Badge Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = headline, onValueChange = { headline = it }, label = { Text("Poster Headline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cta, onValueChange = { cta = it }, label = { Text("Footer / Call to Action") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    scope.launch {
                        PdfToolkitUtils.saveBitmapAndGetShareUri(context, posterBmp, "poster_${System.currentTimeMillis()}.png")
                            .onSuccess { (file, _) -> PdfToolkitUtils.shareFile(context, file, "image/png", "Share Poster") }
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Export High-Res Poster PNG") }
            }
        }
    }
}

@Composable
private fun MindMapCanvasWorkspace() {
    val context = LocalContext.current
    var centerTopic by remember { mutableStateOf("Solución Product Launch") }
    val branches = remember { mutableStateListOf("Research", "Product MVP", "Marketing", "Launch Metrics") }
    var newBranch by remember { mutableStateOf("") }
    val lineColor = MaterialTheme.colorScheme.primary
    val nodeColor = MaterialTheme.colorScheme.primaryContainer

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Canvas(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = minOf(cx, cy) * 0.68f
                    val count = branches.size.coerceAtLeast(1)
                    branches.forEachIndexed { idx, _ ->
                        val angle = (2.0 * Math.PI * idx / count) - Math.PI / 2.0
                        val bx = cx + (radius * cos(angle)).toFloat()
                        val by = cy + (radius * sin(angle)).toFloat()
                        drawLine(color = lineColor, start = Offset(cx, cy), end = Offset(bx, by), strokeWidth = 4f)
                        drawCircle(color = nodeColor, radius = 26f, center = Offset(bx, by))
                    }
                    drawCircle(color = lineColor, radius = 34f, center = Offset(cx, cy))
                }
                OutlinedTextField(value = centerTopic, onValueChange = { centerTopic = it }, label = { Text("Central Node") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newBranch, onValueChange = { newBranch = it }, label = { Text("Add Branch") }, singleLine = true, modifier = Modifier.weight(1f))
                    Button(onClick = { if (newBranch.isNotBlank()) { branches.add(newBranch.trim()); newBranch = "" } }, enabled = newBranch.isNotBlank()) { Text("Add") }
                }
                branches.forEachIndexed { idx, b ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${idx + 1}. $b", style = MaterialTheme.typography.bodySmall)
                        IconButton(onClick = { branches.removeAt(idx) }) { Icon(Icons.Default.Delete, contentDescription = "Remove branch", tint = MaterialTheme.colorScheme.error) }
                    }
                }
                OutlinedButton(onClick = {
                    val outline = buildString {
                        appendLine("Mind Map: $centerTopic")
                        branches.forEach { appendLine("  └── $it") }
                    }
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("MindMap", outline))
                    Toast.makeText(context, "Mind map outline copied", Toast.LENGTH_SHORT).show()
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text("Copy Structured Outline")
                }
            }
        }
    }
}
